package com.example.pr19;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {
    public DbHelper(Context context){
        super(context, "MyDB", null,1);
    }
    public void onCreate(SQLiteDatabase sqLiteDatabase){
        sqLiteDatabase.execSQL("CREATE TABLE Users (" +
                "Id integer primary key autoincrement," +
                "Name text," +
                "Mail text)");
    }
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i,int i1){}
}
