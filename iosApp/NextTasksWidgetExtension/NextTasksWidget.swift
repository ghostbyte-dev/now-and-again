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

private extension Color {
    init(hex: UInt32) {
        self.init(
            red: Double((hex >> 16) & 0xFF) / 255.0,
            green: Double((hex >> 8) & 0xFF) / 255.0,
            blue: Double(hex & 0xFF) / 255.0
        )
    }
}

/// Mirrors the palettes of the app (Color.kt and Theme.kt).
struct WidgetPalette {
    let backgroundColor: Color
    let primaryTextColor: Color
    let primaryColor: Color
    let onPrimaryColor: Color
    let variantTextColor: Color
    let dividerColor: Color
    let track: Color
    let dueTodayTrack: Color
    let success: Color
    let warning: Color
    let danger: Color

    static func current(colorScheme: ColorScheme) -> WidgetPalette {
        let defaults = UserDefaults(suiteName: "group.dev.ghostbyte.nowandagain")
        let mode = defaults?.string(forKey: "theme_mode") ?? "System"

        // Saved by versions where pink was a theme mode; the app migrates it on its next launch.
        if mode == "Pink" { return .pinkLight }

        let dark: Bool
        switch mode {
        case "Light": dark = false
        case "Dark": dark = true
        default: dark = colorScheme == .dark
        }

        switch defaults?.string(forKey: "color_theme") {
        case "Pink": return dark ? .pinkDark : .pinkLight
        default: return dark ? .neutralDark : .neutralLight
        }
    }

    func trackColor(status: TaskItem.TaskStatus) -> Color {
        status == .dueToday ? dueTodayTrack : track
    }

    func barFillColor(status: TaskItem.TaskStatus) -> Color {
        switch status {
        case .doneToday: return success
        case .dueToday: return warning
        case .overdue: return danger
        case .fine: return primaryColor
        }
    }

    func doneButtonBackgroundColor(status: TaskItem.TaskStatus) -> Color {
        barFillColor(status: status)
    }

    var doneButtonIconColor: Color {
        onPrimaryColor
    }

    static let neutralLight = WidgetPalette(
        backgroundColor: Color(hex: 0xF5F5F3),
        primaryTextColor: Color(hex: 0x1A1A1A),
        primaryColor: Color(hex: 0x1A1A1A),
        onPrimaryColor: Color(hex: 0xF5F5F3),
        variantTextColor: Color(hex: 0x5C5C5C),
        dividerColor: Color(hex: 0xCFCFCD).opacity(0.5),
        track: Color(hex: 0xDDDDDB),
        dueTodayTrack: Color(hex: 0xDDDDDB),
        success: Color(hex: 0x2E7D32),
        warning: Color(hex: 0xD97000),
        danger: Color(hex: 0xB3261E)
    )

    static let neutralDark = WidgetPalette(
        backgroundColor: Color(hex: 0x121212),
        primaryTextColor: Color(hex: 0xEDEDED),
        primaryColor: Color(hex: 0xEDEDED),
        onPrimaryColor: Color(hex: 0x121212),
        variantTextColor: Color(hex: 0xA3A3A3),
        dividerColor: Color(hex: 0x333333).opacity(0.5),
        track: Color(hex: 0x3A3A3C),
        dueTodayTrack: Color(hex: 0x3A3A3C),
        success: Color(hex: 0x81C784),
        warning: Color(hex: 0xFFB74D),
        danger: Color(hex: 0xFF5247)
    )

    static let pinkLight = WidgetPalette(
        backgroundColor: Color(hex: 0xFDF0F4),
        primaryTextColor: Color(hex: 0x7D1F42),
        primaryColor: Color(hex: 0xD93A70),
        onPrimaryColor: Color(hex: 0xFDF0F4),
        variantTextColor: Color(hex: 0x804659),
        dividerColor: Color(hex: 0xE4BCCB).opacity(0.5),
        track: Color(hex: 0xE9B7CB),
        dueTodayTrack: Color(hex: 0xF7D7C4),
        success: Color(hex: 0x2D7D46),
        warning: Color(hex: 0xD96B27),
        danger: Color(hex: 0xC02636)
    )

    static let pinkDark = WidgetPalette(
        backgroundColor: Color(hex: 0x1C1015),
        primaryTextColor: Color(hex: 0xFBDCE6),
        primaryColor: Color(hex: 0xFF8FB3),
        onPrimaryColor: Color(hex: 0x1C1015),
        variantTextColor: Color(hex: 0xD3A3B3),
        dividerColor: Color(hex: 0x52333F).opacity(0.5),
        track: Color(hex: 0x432934),
        dueTodayTrack: Color(hex: 0x432934),
        success: Color(hex: 0x81C784),
        warning: Color(hex: 0xFFB74D),
        danger: Color(hex: 0xFF5247)
    )
}

struct NextTasksWidgetEntryView: View {
    var entry: NextTasksEntry
    @Environment(\.widgetFamily) var family
    @Environment(\.colorScheme) var colorScheme

    var body: some View {
        let todayEpochDay = DateHelper.currentEpochDay(for: entry.date)
        let theme = WidgetPalette.current(colorScheme: colorScheme)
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
    let theme: WidgetPalette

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
    let theme: WidgetPalette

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
