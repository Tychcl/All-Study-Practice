package com.example.pr4;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.step_1);
    }

    public void ToAge(View view){
        EditText ET = findViewById(R.id.IText);
        String str = ET.getText().toString();
        setContentView(R.layout.step_2);
        TextView TV = findViewById(R.id.NameView);
        TV.setText(TV.getText().toString().replace("'name'",str));
    }

    public void ToGender(View view){
        EditText ET = findViewById(R.id.AgeText);
        String str = ET.getText().toString();
        setContentView(R.layout.step_3);
        TextView AV = findViewById(R.id.AgeView);
        AV.setText(AV.getText().toString().replace("'age'",str));
    }

    public void ToPhoneEmail(View view){
        setContentView(R.layout.step_4);
    }

}