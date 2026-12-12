package dev.ghostbyte.nowandagain.data

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

private const val APP_GROUP_ID = "group.dev.ghostbyte.nowandagain"

@OptIn(ExperimentalForeignApi::class)
fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val fileManager = NSFileManager.defaultManager
    val containerUrl = fileManager.containerURLForSecurityApplicationGroupIdentifier(APP_GROUP_ID)
    val documentDirectory = fileManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    val targetDir = containerUrl?.path ?: (documentDirectory?.path ?: "")
    val dbFilePath = "$targetDir/nowandagain.db"

    if (containerUrl != null && documentDirectory?.path != null) {
        val oldDir = documentDirectory.path
        if (oldDir != null && oldDir != targetDir) {
            val oldDbPath = "$oldDir/nowandagain.db"
            if (fileManager.fileExistsAtPath(oldDbPath) && !fileManager.fileExistsAtPath(dbFilePath)) {
                listOf("", "-wal", "-shm").forEach { suffix ->
                    val src = "$oldDbPath$suffix"
                    val dst = "$dbFilePath$suffix"
                    if (fileManager.fileExistsAtPath(src)) {
                        fileManager.copyItemAtPath(src, toPath = dst, error = null)
                    }
                }
            }
        }
    }

    return Room.databaseBuilder<AppDatabase>(
        name = dbFilePath,
        factory = { AppDatabaseConstructor.initialize() },
    )
}
