package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CircleEntity
import com.example.data.model.CircleMemberEntity
import com.example.data.model.MessageEntity
import com.example.data.model.PatunganTransactionEntity
import com.example.data.model.ReportEntity
import com.example.data.model.UserEntity

@Database(
    entities = [
        UserEntity::class,
        CircleEntity::class,
        CircleMemberEntity::class,
        MessageEntity::class,
        PatunganTransactionEntity::class,
        ReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ZmaroDatabase : RoomDatabase() {
    abstract fun zmaroDao(): ZmaroDao

    companion object {
        @Volatile
        private var INSTANCE: ZmaroDatabase? = null

        fun getInstance(context: Context): ZmaroDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZmaroDatabase::class.java,
                    "zmaro_fellows.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
