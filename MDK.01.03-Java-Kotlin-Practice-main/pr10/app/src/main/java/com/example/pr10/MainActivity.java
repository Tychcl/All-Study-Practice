package com.example.pr10;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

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
    public void Consider(View view){
        EditText tbRate = findViewById(R.id.tbRate);
        EditText tbCount = findViewById(R.id.tbSum);
        TextView tvResult = findViewById(R.id.tbResult);
        Switch dollar = findViewById(R.id.switch1);

        if(tbRate.getText().length() == 0){
            AlertDialog("Уведомление", "Введите курс доллара");
            return;
        }
        if(tbCount.getText().length() == 0){
            AlertDialog("Уведомление", "Введите количество валюты");
            return;
        }
        float f_rate = Float.parseFloat(String.valueOf(tbRate.getText()));
        float f_count = Float.parseFloat(String.valueOf(tbCount.getText()));

        String composition = "";
        if(dollar.isChecked()){
            composition = f_count*f_rate + "СЂ.";
        }else{
            composition = f_count/f_rate + "$.";
        }
        tvResult.setText(composition);
    }
    //123
    public void URL(View view){
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(("https://www.sberbank.ru/ru/quotes/currencies")));
        startActivity(intent);
    }
    public void AlertDialog(String title, String message){
        AlertDialog.Builder builder = new AlertDialog.Builder((MainActivity.this));
        builder.setTitle(title).setMessage(message).setCancelable(false).setNegativeButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        AlertDialog Alert = builder.create();
        Alert.show();
    }

}