package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AgniLogDao
import com.example.data.local.dao.ApothecaryFavoriteDao
import com.example.data.local.dao.HydrationDao
import com.example.data.local.dao.RhythmDao
import com.example.data.local.entity.AgniLogEntity
import com.example.data.local.entity.ApothecaryFavoriteEntity
import com.example.data.local.entity.HydrationRecordEntity
import com.example.data.local.entity.RhythmSnapshotEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Database(
    entities = [
        AgniLogEntity::class,
        RhythmSnapshotEntity::class,
        HydrationRecordEntity::class,
        ApothecaryFavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UkuxDatabase : RoomDatabase() {
    abstract fun agniLogDao(): AgniLogDao
    abstract fun rhythmDao(): RhythmDao
    abstract fun hydrationDao(): HydrationDao
    abstract fun apothecaryFavoriteDao(): ApothecaryFavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: UkuxDatabase? = null

        fun getInstance(context: Context): UkuxDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): UkuxDatabase {
            return Room.databaseBuilder(
                context,
                UkuxDatabase::class.java,
                "ukux_ulew_local.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        seedInitialEditorialSamples(db)
                    }
                })
                .build()
        }

        private fun seedInitialEditorialSamples(db: SupportSQLiteDatabase) {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            fun daysAgo(days: Int): Pair<Long, String> {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -days)
                return cal.timeInMillis to fmt.format(cal.time)
            }

            val (ts1, date1) = daysAgo(1)
            val (ts2, date2) = daysAgo(2)
            val (ts3, date3) = daysAgo(4)
            val (ts4, date4) = daysAgo(5)

            db.execSQL(
                """
                INSERT INTO agni_logs (timestamp, dateKey, mealWindow, sensations, sleepQuality, serenityLevel, dinnerHour, notes)
                VALUES
                ($ts1, '$date1', 'Cena', 'Ligereza,Calma', 5, 4, 19.5, 'Crema tibia de calabaza con semillas de hinojo e infusión de manzanilla.'),
                ($ts2, '$date2', 'Comida principal', 'Buena energía,Ligereza', 4, 4, 19.25, 'Lentejas suaves con comino y un toque de jengibre fresco al mediodía.'),
                ($ts3, '$date3', 'Cena', 'Pesadez,Inflamación', 3, 3, 21.5, 'Cena más tarde y fría por trabajo; noté el descanso más liviano.'),
                ($ts4, '$date4', 'Comida principal', 'Calma,Ligereza', 5, 5, 19.0, 'Verduras de estación al vapor con ghee artesanal y caminata breve tras comer.')
                """.trimIndent()
            )

            db.execSQL(
                """
                INSERT INTO apothecary_favorites (itemId, savedAt)
                VALUES ('jengibre', $ts1), ('hinojo', $ts2), ('manzanilla', $ts3)
                """.trimIndent()
            )
        }
    }
}
