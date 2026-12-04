package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * 3. Database:
 * Entity와 DAO를 하나로 묶어 실제 SQLite 데이터베이스를 관리하는 클래스입니다.
 * 앱 전체에서 단 하나의 인스턴스(싱글톤)만 만들어 사용합니다.
 */
@Database(entities = [ProfileEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

  abstract fun profileDao(): ProfileDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "self_intro_database",
              )
              .addCallback(InitialProfileCallback())
              .build()
          INSTANCE = instance
          instance
        }
    }
  }

  /**
   * 앱을 처음 설치해 데이터베이스가 최초로 생성될 때 기본 자기소개 데이터를 1건 넣어줍니다.
   * 이후 수정하거나 삭제한 내용은 앱을 껐다 켜도 그대로 유지됩니다.
   */
  private class InitialProfileCallback : Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
      super.onCreate(db)
      db.execSQL(
        "INSERT INTO profiles (name, department, interests, dream) VALUES (?, ?, ?, ?)",
        arrayOf(
          "송주호",
          "컴퓨터공학과",
          "인공지능, 앱 개발",
          "저는 훌륭한 AI 개발자가 되고 싶습니다!",
        ),
      )
    }
  }
}
