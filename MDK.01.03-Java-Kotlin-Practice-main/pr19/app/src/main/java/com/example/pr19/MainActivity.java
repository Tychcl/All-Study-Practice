package com.example.pr19;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    EditText EtName, EtMail;
    TextView TvContent;
    DbHelper DbHelper;
    SQLiteDatabase DB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        EtName = findViewById(R.id.etName);
        EtMail = findViewById(R.id.etMail);
        TvContent = findViewById(R.id.tvContent);

        DbHelper = new DbHelper(this);
        DB = DbHelper.getWritableDatabase();
    }

    public void onAdd(View view){
        ContentValues CV = new ContentValues();
        CV.put("Name", EtName.getText().toString());
        CV.put("Mail", EtMail.getText().toString());
        DB.insert("Users", null,CV);
        onRead(view);
    }

    public void onRead(View view){
        String Data = "";
        Cursor Cursor = DB.query("Users",null,null,null,null,null,null);
        if(Cursor.moveToFirst())
            do{
                Data += "Id=" + Cursor.getInt(0)+ ", Name="+Cursor.getString(1) + ", Mail=" + Cursor.getString(2)+ "\r\n";
            }while  (Cursor.moveToNext());
        Cursor.close();
        TvContent.setText(Data);
    }

    public void onDelete(View view){
        DB.delete("Users",null,null);
        onRead(view);
    }
}