package com.example.pr12;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }
    public void OnArrange(View view ){
        EditText editText = findViewById(R.id.editText);
        EditText editText1 = findViewById(R.id.editText1);
        EditText editText2 = findViewById(R.id.editText2);
        if(editText.getText().length() == 0) AlertDialog("Уведомление", "Пожалуйста, укажите фамилию, имя и отчество");
        else if(editText1.getText().length() == 0) AlertDialog("Уведомление", "Пожалуйста, укажите номер телефона");
        else if(editText2.getText().length() == 0) AlertDialog("Уведомление", "Пожалуйста, укажите адрес доставки");
        else {
            AlertDialog("Уведомление","Заказ успешно оформлен");
        }
    }
    public void AlertDialog(String title, String message){
        AlertDialog.Builder Builder = new AlertDialog.Builder(MainActivity.this);
        Builder.setTitle(title).setMessage(message).setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        AlertDialog Alert = Builder.create();
        Alert.show();
    }
}