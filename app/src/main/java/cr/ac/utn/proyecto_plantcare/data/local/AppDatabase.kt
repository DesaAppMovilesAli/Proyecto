package cr.ac.utn.proyecto_plantcare.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PlantEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun plantDao(): PlantDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `plants_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `species` TEXT NOT NULL,
                        `location` TEXT NOT NULL,
                        `wateringFrequency` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `photo` TEXT NOT NULL,
                        `acquisitionDate` TEXT NOT NULL,
                        `locationName` TEXT NOT NULL,
                        `latitude` REAL,
                        `longitude` REAL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT INTO `plants_new` (
                        `id`,
                        `name`,
                        `species`,
                        `location`,
                        `wateringFrequency`,
                        `notes`,
                        `photo`,
                        `acquisitionDate`,
                        `locationName`,
                        `latitude`,
                        `longitude`
                    )
                    SELECT
                        ROW_NUMBER() OVER (ORDER BY rowid),
                        `name`,
                        `species`,
                        `location`,
                        `wateringFrequency`,
                        `notes`,
                        `photo`,
                        `acquisitionDate`,
                        `locationName`,
                        `latitude`,
                        `longitude`
                    FROM `plants`
                    """.trimIndent()
                )

                db.execSQL("DROP TABLE `plants`")

                db.execSQL(
                    "ALTER TABLE `plants_new` RENAME TO `plants`"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "plantcare_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}


