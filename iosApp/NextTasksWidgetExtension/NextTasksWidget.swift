import SwiftUI
import WidgetKit
import AppIntents
import SQLite3

// MARK: - Task Model & Database Manager

struct TaskItem: Identifiable {
    let id: Int64
    let name: String
    let intervalDays: Int
    let createdDateEpochDay: Int
    let lastDoneDateEpochDay: Int?

    var startDate: Int {
        lastDoneDateEpochDay ?? (createdDateEpochDay - 1)
    }

    var dueDateEpochDay: Int {
        startDate + intervalDays
    }

    func daysLeft(todayEpochDay: Int) -> Int {
        dueDateEpochDay - todayEpochDay
    }

    func progress(now: Date = Date(), todayEpochDay: Int) -> Float {
        let daysSinceStart = todayEpochDay - startDate
        let calendar = Calendar.current
        let hour = calendar.component(.hour, from: now)
        let minute = calendar.component(.minute, from: now)
        let second = calendar.component(.second, from: now)
        let fractionOfToday = Float(hour * 3600 + minute * 60 + second) / 86400.0
        let p = (Float(daysSinceStart - 1) + fractionOfToday) / Float(intervalDays)
        return max(0.0, p)
    }

    enum TaskStatus {
        case doneToday, fine, dueToday, overdue
    }

    func status(todayEpochDay: Int) -> TaskStatus {
        if let done = lastDoneDateEpochDay, done >= todayEpochDay {
            return .doneToday
        } else if daysLeft(todayEpochDay: todayEpochDay) < 0 {
            return .overdue
        } else if daysLeft(todayEpochDay: todayEpochDay) == 0 {
            return .dueToday
        } else {
            return .fine
        }
    }

    func dueLabel(todayEpochDay: Int) -> String {
        let left = daysLeft(todayEpochDay: todayEpochDay)
        let savedLang = UserDefaults(suiteName: "group.dev.ghostbyte.nowandagain")?.string(forKey: "app_language")
        let lang = savedLang ?? Locale.current.languageCode ?? "en"
        let isGerman = lang.starts(with: "de")

        if left == -1 {
            return isGerman ? "1 Tag überfällig" : "1 day overdue"
        } else if left < -1 {
            return isGerman ? String(format: "%d Tage überfällig", abs(left)) : String(format: "%d days overdue", abs(left))
        } else if left == 0 {
            return isGerman ? "Heute fällig" : "Due today"
        } else if left == 1 {
            return isGerman ? "Bis morgen" : "Until tomorrow"
        } else if left < 7 {
            let dueDate = DateHelper.dateFromEpochDay(dueDateEpochDay)
            let formatter = DateFormatter()
            formatter.locale = Locale(identifier: isGerman ? "de" : "en")
            formatter.dateFormat = "EEEE"
            return isGerman ? "Bis \(formatter.string(from: dueDate))" : "Until \(formatter.string(from: dueDate))"
        } else {
            let dueDate = DateHelper.dateFromEpochDay(dueDateEpochDay)
            let formatter = DateFormatter()
            formatter.locale = Locale(identifier: isGerman ? "de" : "en")
            formatter.dateFormat = "d. MMM"
            return isGerman ? "Bis \(formatter.string(from: dueDate))" : "Until \(formatter.string(from: dueDate))"
        }
    }
}

enum DateHelper {
    static func currentEpochDay(for date: Date = Date()) -> Int {
        let calendar = Calendar.current
        let startOfDay = calendar.startOfDay(for: date)
        let epoch = calendar.date(from: DateComponents(year: 1970, month: 1, day: 1)) ?? Date(timeIntervalSince1970: 0)
        return calendar.dateComponents([.day], from: epoch, to: startOfDay).day ?? 0
    }

    static func dateFromEpochDay(_ epochDay: Int) -> Date {
        let calendar = Calendar.current
        let epoch = calendar.date(from: DateComponents(year: 1970, month: 1, day: 1)) ?? Date(timeIntervalSince1970: 0)
        return calendar.date(byAdding: .day, value: epochDay, to: epoch) ?? Date()
    }
}

final class DatabaseManager {
    static let shared = DatabaseManager()
    private let appGroupId = "group.dev.ghostbyte.nowandagain"

    private var dbPath: String {
        if let containerURL = FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: appGroupId) {
            return containerURL.appendingPathComponent("nowandagain.db").path
        }
        let docs = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first?.path ?? ""
        return "\(docs)/nowandagain.db"
    }

    func fetchActiveTasks() -> [TaskItem] {
        var db: OpaquePointer?
        guard sqlite3_open_v2(dbPath, &db, SQLITE_OPEN_READONLY, nil) == SQLITE_OK else {
            sqlite3_close(db)
            return []
        }
        defer { sqlite3_close(db) }

        let query = "SELECT id, name, intervalDays, createdDate, lastDoneDate FROM tasks WHERE archived = 0"
        var stmt: OpaquePointer?
        var tasks: [TaskItem] = []

        if sqlite3_prepare_v2(db, query, -1, &stmt, nil) == SQLITE_OK {
            while sqlite3_step(stmt) == SQLITE_ROW {
                let id = sqlite3_column_int64(stmt, 0)
                let name = String(cString: sqlite3_column_text(stmt, 1))
                let intervalDays = Int(sqlite3_column_int(stmt, 2))
                let createdDateEpochDay = Int(sqlite3_column_int64(stmt, 3))
                let lastDoneDateEpochDay: Int? = sqlite3_column_type(stmt, 4) != SQLITE_NULL ? Int(sqlite3_column_int64(stmt, 4)) : nil

                tasks.append(TaskItem(
                    id: id,
                    name: name,
                    intervalDays: intervalDays,
                    createdDateEpochDay: createdDateEpochDay,
                    lastDoneDateEpochDay: lastDoneDateEpochDay
                ))
            }
        }
        sqlite3_finalize(stmt)

        let todayEpochDay = DateHelper.currentEpochDay()
        let now = Date()

        return tasks.sorted { a, b in
            let leftA = a.daysLeft(todayEpochDay: todayEpochDay)
            let leftB = b.daysLeft(todayEpochDay: todayEpochDay)
            if leftA != leftB {
                return leftA < leftB
            }
            return a.progress(now: now, todayEpochDay: todayEpochDay) > b.progress(now: now, todayEpochDay: todayEpochDay)
        }
    }

    func markTaskDone(id: Int64) {
        var db: OpaquePointer?
        guard sqlite3_open_v2(dbPath, &db, SQLITE_OPEN_READWRITE, nil) == SQLITE_OK else {
            sqlite3_close(db)
            return
        }
        defer { sqlite3_close(db) }

        let todayEpochDay = DateHelper.currentEpochDay()
        let sql = "UPDATE tasks SET lastDoneDate = ? WHERE id = ?"
        var stmt: OpaquePointer?

        if sqlite3_prepare_v2(db, sql, -1, &stmt, nil) == SQLITE_OK {
            sqlite3_bind_int64(stmt, 1, Int64(todayEpochDay))
            sqlite3_bind_int64(stmt, 2, id)
            sqlite3_step(stmt)
        }
        sqlite3_finalize(stmt)
    }
}

// MARK: - AppIntent for Interactive Done Button

struct MarkTaskDoneIntent: AppIntent {
    static var title: LocalizedStringResource = "Mark Task Done"
    static var openAppWhenRun: Bool = false

    @Parameter(title: "Task ID")
    var taskId: Int

    init() {}
    init(taskId: Int64) {
        self.taskId = Int(taskId)
    }

    func perform() async throws -> some IntentResult {
        DatabaseManager.shared.markTaskDone(id: Int64(taskId))
        WidgetCenter.shared.reloadAllTimelines()
        return .result()
    }
}

// MARK: - Timeline Provider & Entry

struct NextTasksEntry: TimelineEntry {
    let date: Date
    let tasks: [TaskItem]
}

struct NextTasksTimelineProvider: TimelineProvider {
    func placeholder(in context: Context) -> NextTasksEntry {
        NextTasksEntry(date: Date(), tasks: [
            TaskItem(id: 1, name: "Sample Task", intervalDays: 7, createdDateEpochDay: DateHelper.currentEpochDay() - 3, lastDoneDateEpochDay: nil)
        ])
    }

    func getSnapshot(in context: Context, completion: @escaping (NextTasksEntry) -> Void) {
        let tasks = DatabaseManager.shared.fetchActiveTasks()
        completion(NextTasksEntry(date: Date(), tasks: tasks))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<NextTasksEntry>) -> Void) {
        let tasks = DatabaseManager.shared.fetchActiveTasks()
        let entry = NextTasksEntry(date: Date(), tasks: tasks)

        let calendar = Calendar.current
        let nextUpdate = calendar.nextDate(after: Date(), matching: DateComponents(hour: 0, minute: 1), matchingPolicy: .nextTime) ?? Date().addingTimeInterval(1800)

        let timeline = Timeline(entries: [entry], policy: .after(nextUpdate))
        completion(timeline)
    }
}

// MARK: - SwiftUI Views & Theme Resolution

enum AppThemeMode {
    case system, light, dark, pink

    static func current(colorScheme: ColorScheme) -> AppThemeMode {
        let str = UserDefaults(suiteName: "group.dev.ghostbyte.nowandagain")?.string(forKey: "theme_mode") ?? "System"
        switch str {
        case "Light": return .light
        case "Dark": return .dark
        case "Pink": return .pink
        default: return colorScheme == .dark ? .dark : .light
        }
    }

    var backgroundColor: Color {
        switch self {
        case .pink:
            return Color(red: 0xFD/255.0, green: 0xF0/255.0, blue: 0xF4/255.0)
        case .dark:
            return Color(red: 0x12/255.0, green: 0x12/255.0, blue: 0x12/255.0)
        case .light, .system:
            return Color(red: 0xF5/255.0, green: 0xF5/255.0, blue: 0xF3/255.0)
        }
    }

    var primaryTextColor: Color {
        switch self {
        case .pink:
            return Color(red: 0x7D/255.0, green: 0x1F/255.0, blue: 0x42/255.0)
        case .dark:
            return Color(red: 0xED/255.0, green: 0xED/255.0, blue: 0xED/255.0)
        case .light, .system:
            return Color(red: 0x1A/255.0, green: 0x1A/255.0, blue: 0x1A/255.0)
        }
    }

    var primaryColor: Color {
        switch self {
        case .pink:
            return Color(red: 0xD9/255.0, green: 0x3A/255.0, blue: 0x70/255.0)
        case .dark:
            return primaryTextColor
        case .light, .system:
            return primaryTextColor
        }
    }

    var variantTextColor: Color {
        switch self {
        case .pink:
            return Color(red: 0x80/255.0, green: 0x46/255.0, blue: 0x59/255.0)
        case .dark:
            return Color(red: 0xA3/255.0, green: 0xA3/255.0, blue: 0xA3/255.0)
        case .light, .system:
            return Color(red: 0x5C/255.0, green: 0x5C/255.0, blue: 0x5C/255.0)
        }
    }

    var dividerColor: Color {
        switch self {
        case .pink:
            return Color(red: 0xE4/255.0, green: 0xBC/255.0, blue: 0xCB/255.0).opacity(0.5)
        case .dark:
            return Color(red: 0x33/255.0, green: 0x33/255.0, blue: 0x33/255.0).opacity(0.5)
        case .light, .system:
            return Color(red: 0xCF/255.0, green: 0xCF/255.0, blue: 0xCD/255.0).opacity(0.5)
        }
    }

    func doneButtonBackgroundColor(status: TaskItem.TaskStatus) -> Color {
        barFillColor(status: status)
    }

    var doneButtonIconColor: Color {
        backgroundColor
    }

    func trackColor(status: TaskItem.TaskStatus) -> Color {
        switch self {
        case .pink:
            if status == .dueToday {
                return Color(red: 0xF7/255.0, green: 0xD7/255.0, blue: 0xC4/255.0)
            }
            return Color(red: 0xE9/255.0, green: 0xB7/255.0, blue: 0xCB/255.0)
        case .dark:
            return Color(red: 0x2A/255.0, green: 0x2A/255.0, blue: 0x2A/255.0)
        case .light, .system:
            return Color(red: 0xDD/255.0, green: 0xDD/255.0, blue: 0xDB/255.0)
        }
    }

    func barFillColor(status: TaskItem.TaskStatus) -> Color {
        switch status {
        case .doneToday:
            switch self {
            case .pink:
                return Color(red: 0x2D/255.0, green: 0x7D/255.0, blue: 0x46/255.0)
            case .dark:
                return Color(red: 0x81/255.0, green: 0xC7/255.0, blue: 0x84/255.0)
            case .light, .system:
                return Color(red: 0x2E/255.0, green: 0x7D/255.0, blue: 0x32/255.0)
            }
        case .dueToday:
            switch self {
            case .pink:
                return Color(red: 0xD9/255.0, green: 0x6B/255.0, blue: 0x27/255.0)
            case .dark:
                return Color(red: 0xFF/255.0, green: 0xB7/255.0, blue: 0x4D/255.0)
            case .light, .system:
                return Color(red: 0xD9/255.0, green: 0x70/255.0, blue: 0x00/255.0)
            }
        case .overdue:
            switch self {
            case .pink:
                return Color(red: 0xC0/255.0, green: 0x26/255.0, blue: 0x36/255.0)
            case .dark:
                return Color(red: 0xFF/255.0, green: 0x52/255.0, blue: 0x47/255.0)
            case .light, .system:
                return Color(red: 0xB3/255.0, green: 0x26/255.0, blue: 0x1E/255.0)
            }
        case .fine:
            return primaryColor
        }
    }
}

struct NextTasksWidgetEntryView: View {
    var entry: NextTasksEntry
    @Environment(\.widgetFamily) var family
    @Environment(\.colorScheme) var colorScheme

    var body: some View {
        let todayEpochDay = DateHelper.currentEpochDay(for: entry.date)
        let theme = AppThemeMode.current(colorScheme: colorScheme)
        let savedLang = UserDefaults(suiteName: "group.dev.ghostbyte.nowandagain")?.string(forKey: "app_language")
        let lang = savedLang ?? Locale.current.languageCode ?? "en"
        let isGerman = lang.starts(with: "de")

        Group {
            if entry.tasks.isEmpty {
                VStack {
                    Spacer()
                    HStack {
                        Spacer()
                        Text(isGerman ? "Keine anstehenden Aufgaben" : "No upcoming tasks")
                            .font(.subheadline)
                            .foregroundColor(theme.variantTextColor)
                        Spacer()
                    }
                    Spacer()
                }
            } else {
                switch family {
                case .systemSmall:
                    if let firstTask = entry.tasks.first {
                        VStack(alignment: .leading, spacing: 6) {
                            TaskRowView(task: firstTask, now: entry.date, todayEpochDay: todayEpochDay, theme: theme)
                            Spacer(minLength: 0)
                        }
                        .padding(12)
                    }
                default:
                    VStack(alignment: .leading, spacing: 0) {
                        ForEach(Array(entry.tasks.prefix(family == .systemMedium ? 2 : 5).enumerated()), id: \.element.id) { index, task in
                            if index > 0 {
                                Divider()
                                    .background(theme.dividerColor)
                                    .padding(.horizontal, 12)
                            }
                            TaskRowView(task: task, now: entry.date, todayEpochDay: todayEpochDay, theme: theme)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 8)
                        }
                        Spacer(minLength: 0)
                    }
                }
            }
        }
        .containerBackground(for: .widget) {
            theme.backgroundColor
        }
    }
}

struct CheckIconShape: Shape {
    func path(in rect: CGRect) -> Path {
        let scaleX = rect.width / 24.0
        let scaleY = rect.height / 24.0
        var path = Path()
        path.move(to: CGPoint(x: 5.0 * scaleX, y: 12.5 * scaleY))
        path.addLine(to: CGPoint(x: 9.5 * scaleX, y: 17.0 * scaleY))
        path.addLine(to: CGPoint(x: 19.0 * scaleX, y: 7.5 * scaleY))
        return path
    }
}

struct CheckIconView: View {
    var color: Color
    var size: CGFloat = 20

    var body: some View {
        CheckIconShape()
            .stroke(color, style: StrokeStyle(lineWidth: 2.5 * (size / 24.0), lineCap: .round, lineJoin: .round))
            .frame(width: size, height: size)
    }
}

struct TaskRowView: View {
    let task: TaskItem
    let now: Date
    let todayEpochDay: Int
    let theme: AppThemeMode

    var body: some View {
        let status = task.status(todayEpochDay: todayEpochDay)
        let progress = status == .doneToday ? 1.0 : task.progress(now: now, todayEpochDay: todayEpochDay)

        VStack(alignment: .leading, spacing: 6) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(task.name)
                        .font(.system(size: 16, weight: .bold))
                        .lineLimit(1)
                        .foregroundColor(theme.primaryTextColor)
                    Text(task.dueLabel(todayEpochDay: todayEpochDay))
                        .font(.system(size: 12))
                        .lineLimit(1)
                        .foregroundColor(theme.variantTextColor)
                }
                Spacer(minLength: 8)
                if status == .doneToday {
                    CheckIconView(color: theme.variantTextColor, size: 20)
                        .frame(width: 36, height: 36)
                } else {
                    Button(intent: MarkTaskDoneIntent(taskId: task.id)) {
                        CheckIconView(color: theme.doneButtonIconColor, size: 20)
                            .frame(width: 36, height: 36)
                            .background(
                                RoundedRectangle(cornerRadius: 8)
                                    .fill(theme.doneButtonBackgroundColor(status: status))
                            )
                    }
                    .buttonStyle(.plain)
                }
            }
            SegmentedProgressBar(
                progress: progress,
                intervalDays: task.intervalDays,
                status: status,
                theme: theme
            )
        }
    }
}

struct SegmentedProgressBar: View {
    let progress: Float
    let intervalDays: Int
    let status: TaskItem.TaskStatus
    let theme: AppThemeMode

    var body: some View {
        GeometryReader { geometry in
            let totalWidth = geometry.size.width
            let gap: CGFloat = 2.0
            let days = max(1, intervalDays)
            let fits = (totalWidth - gap * CGFloat(days - 1)) / CGFloat(days) >= gap * 2
            let count = fits ? days : 1

            HStack(spacing: gap) {
                ForEach(0..<count, id: \.self) { i in
                    let part = min(max(progress * Float(count) - Float(i), 0.0), 1.0)
                    ZStack(alignment: .leading) {
                        RoundedRectangle(cornerRadius: 3)
                            .fill(theme.trackColor(status: status))
                        if part > 0 {
                            GeometryReader { segGeo in
                                RoundedRectangle(cornerRadius: 3)
                                    .fill(theme.barFillColor(status: status))
                                    .frame(width: segGeo.size.width * CGFloat(part))
                            }
                        }
                    }
                    .frame(height: 8)
                }
            }
            .clipShape(RoundedRectangle(cornerRadius: 3))
        }
        .frame(height: 8)
    }
}

// MARK: - Main Widget Bundle Definition

@main
struct NextTasksWidgetBundle: WidgetBundle {
    var body: some Widget {
        NextTasksWidget()
    }
}

struct NextTasksWidget: Widget {
    let kind: String = "NextTasksWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: NextTasksTimelineProvider()) { entry in
            NextTasksWidgetEntryView(entry: entry)
        }
        .configurationDisplayName("Next Tasks")
        .description("Displays your upcoming tasks and progress.")
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge])
    }
}
