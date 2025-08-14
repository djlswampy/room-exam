package com.example.roomexam;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {User.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    public abstract UserDao userDao();

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // 임시 테이블 생성
            database.execSQL("CREATE TABLE users_temp (uid INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, first_name TEXT, last_name TEXT)");
            // 기존 데이터를 임시 테이블로 복사
            database.execSQL("INSERT INTO users_temp (uid, first_name, last_name) SELECT uid, first_name, last_name FROM User");
            // 원래 테이블 삭제
            database.execSQL("DROP TABLE User");
            // 임시 테이블의 이름을 원래 테이블 이름으로 변경
            database.execSQL("ALTER TABLE users_temp RENAME TO User");
        }
    };
}
