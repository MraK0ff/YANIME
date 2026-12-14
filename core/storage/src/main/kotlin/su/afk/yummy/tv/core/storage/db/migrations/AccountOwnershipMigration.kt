package su.afk.yummy.tv.core.storage.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Объединённая миграция 71→72 для YANIME: сначала восстановление таблицы
 * home_new_release_history (YANIME), затем разделение локальных данных по аккаунтам
 * (upstream). Обе стороны используют один шаг версии, поэтому миграции объединены здесь —
 * Room выполняет только одну миграцию на пару версий.
 */
internal fun migration71to72(ownerId: () -> Int) = object : Migration(71, 72) {
    override fun migrate(db: SupportSQLiteDatabase) {
        repairHomeNewReleaseHistorySchema(db)
        accountOwnershipMigration(ownerId).migrate(db)
    }
}

/**
 * Repairs every table introduced by the account-scoped storage transition for installs
 * already at version 74. Existing owner IDs are retained; legacy rows receive the active
 * local account ID, matching the original 71→72 ownership migration.
 */
internal fun migration74to75(ownerId: () -> Int) = object : Migration(74, 75) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val owner = ownerId().coerceAtLeast(0)
        repairHomeNewReleaseHistorySchema(db)
        repairLibraryOwnerSchema(db, owner)
        repairWatchProgressOwnerSchema(db, owner)
        repairWatchLaterOwnerSchema(db, owner)
        repairContinueWatchingSuppressionsOwnerSchema(db, owner)
        repairPendingMutationsOwnerSchema(db, owner)
        MIGRATION_74_75.migrate(db)
    }
}

/** Делит локальные данные по аккаунтам, сохраняя записи предыдущей схемы. */
internal fun accountOwnershipMigration(ownerId: () -> Int) = object : Migration(71, 72) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val owner = ownerId().coerceAtLeast(0)
        db.rebuildOwnedTable(
            table = "watch_progress",
            ownerId = owner,
            primaryKey = "animeId, episode",
            indexedColumn = "updatedAt",
            columns = linkedMapOf(
                "animeId" to "INTEGER",
                "episode" to "TEXT",
                "videoId" to "INTEGER",
                "episodeUrl" to "TEXT",
                "positionMs" to "INTEGER",
                "durationMs" to "INTEGER",
                "updatedAt" to "INTEGER",
                "animeTitle" to "TEXT",
                "posterUrl" to "TEXT",
                "playerName" to "TEXT",
                "dubbing" to "TEXT",
                "screenshotUrl" to "TEXT",
            ),
        )
        db.rebuildOwnedTable(
            table = "watch_later",
            ownerId = owner,
            primaryKey = "animeId, episode",
            indexedColumn = "addedAt",
            columns = linkedMapOf(
                "animeId" to "INTEGER",
                "episode" to "TEXT",
                "animeTitle" to "TEXT",
                "posterUrl" to "TEXT",
                "screenshotUrl" to "TEXT",
                "addedAt" to "INTEGER",
            ),
        )
        db.rebuildOwnedTable(
            table = "continue_watching_suppressions",
            ownerId = owner,
            primaryKey = "animeId",
            indexedColumn = "suppressedAt",
            columns = linkedMapOf("animeId" to "INTEGER", "suppressedAt" to "INTEGER"),
        )
        db.execSQL("ALTER TABLE pending_mutations ADD COLUMN ownerId INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE pending_mutations SET ownerId = ?", arrayOf(if (owner > 0) owner else -1))
        db.rebuildLibraryTable(owner)
    }
}

private fun SupportSQLiteDatabase.rebuildLibraryTable(ownerId: Int) {
    val columnNames = listOf(
        "animeId",
        "title",
        "posterSmallUrl",
        "posterMediumUrl",
        "posterBigUrl",
        "posterFullsizeUrl",
        "posterMegaUrl",
        "addedAt",
        "listId",
        "isFavorite",
        "listUpdatedAt",
        "favoriteUpdatedAt",
        "userRating",
        "year",
        "rating",
        "nextEpisodeAtSeconds",
        "season",
        "kind",
        "releaseStatus",
    ).joinToString()

    execSQL("ALTER TABLE library RENAME TO legacy_library")
    execSQL(
        """
        CREATE TABLE library (
            animeId INTEGER NOT NULL,
            title TEXT NOT NULL,
            posterSmallUrl TEXT,
            posterMediumUrl TEXT,
            posterBigUrl TEXT,
            posterFullsizeUrl TEXT,
            posterMegaUrl TEXT,
            addedAt INTEGER NOT NULL,
            listId INTEGER NOT NULL,
            isFavorite INTEGER NOT NULL,
            listUpdatedAt INTEGER NOT NULL,
            favoriteUpdatedAt INTEGER NOT NULL,
            userRating INTEGER,
            year INTEGER,
            rating REAL,
            nextEpisodeAtSeconds INTEGER,
            season TEXT,
            kind TEXT,
            releaseStatus TEXT,
            ownerId INTEGER NOT NULL,
            PRIMARY KEY(ownerId, animeId)
        )
        """.trimIndent(),
    )
    execSQL(
        "INSERT INTO library ($columnNames, ownerId) SELECT $columnNames, ? FROM legacy_library",
        arrayOf(ownerId),
    )
    execSQL("DROP TABLE legacy_library")
    execSQL("CREATE INDEX index_library_addedAt ON library (addedAt)")
}

/** Пересоздаёт таблицу с составным ключом и возвращает прежний индекс. */
private fun SupportSQLiteDatabase.rebuildOwnedTable(
    table: String,
    ownerId: Int,
    primaryKey: String,
    indexedColumn: String,
    columns: Map<String, String>,
) {
    val oldTable = "legacy_$table"
    val definitions = columns.entries.joinToString { (name, type) -> "$name $type NOT NULL" }
    val columnNames = columns.keys.joinToString()
    execSQL("ALTER TABLE $table RENAME TO $oldTable")
    execSQL("CREATE TABLE $table ($definitions, ownerId INTEGER NOT NULL, PRIMARY KEY(ownerId, $primaryKey))")
    execSQL(
        "INSERT INTO $table ($columnNames, ownerId) SELECT $columnNames, ? FROM $oldTable",
        arrayOf(ownerId),
    )
    execSQL("DROP TABLE $oldTable")
    execSQL("CREATE INDEX index_${table}_$indexedColumn ON $table ($indexedColumn)")
}
