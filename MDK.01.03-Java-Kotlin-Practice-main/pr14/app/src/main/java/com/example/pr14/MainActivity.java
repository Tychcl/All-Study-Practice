package com.example.pr14;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    public Boolean selectRear;
    public Boolean selectBiceps;
    public Boolean selectTriceps;
    public Boolean selectMuscles;
    public int nLayout = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void OnLayout(View view) {
        if (nLayout == 0) {
            setContentView(R.layout.step_1);
            nLayout = 1;
        } else if (nLayout == 1) {
            EditText tdFirstname = findViewById(R.id.tdFirstname);
            EditText tdLastname = findViewById(R.id.tbLastname);

            if (String.valueOf(tdFirstname.getText()).isEmpty()) {
                AlertDialog("Уведомление", "Необходимо ввести имя пользователя");
                return;
            } else if (String.valueOf(tdLastname.getText()).isEmpty()) {
                AlertDialog("Уведомление", "Необходимо ввести фамилию пользователя");
                return;
            } else {
                setContentView(R.layout.step_2);
                nLayout = 2;
            }
        } else if (nLayout == 2) {
            RadioGroup rgPeriod = findViewById(R.id.rgPeriod);

            if (rgPeriod.getCheckedRadioButtonId() == -1) {
                AlertDialog("Уведомление", "Необходимо выбрать переодичность занятий");
                return;
            } else {
                setContentView(R.layout.step_3);
                nLayout = 3;
            }
        } else if (nLayout == 3) {
            CheckBox isRear = findViewById(R.id.isRear);
            CheckBox isBiceps = findViewById(R.id.isBiceps);
            CheckBox isTriceps = findViewById(R.id.isTriceps);
            CheckBox isMuscles = findViewById(R.id.isMuscles);

            if (isRear.isChecked() ||
                    isBiceps.isChecked() ||
                    isTriceps.isChecked() ||
                    isMuscles.isChecked()) {

                selectRear = isRear.isChecked();
                selectBiceps = isBiceps.isChecked();
                selectTriceps = isTriceps.isChecked();
                selectMuscles = isMuscles.isChecked();

                setContentView(R.layout.step_4);
                nLayout = 4;
            } else {
                AlertDialog("Уведомление", "Необходимо выбрать часть тела для тренировок");
                return;
            }
        } else if (nLayout == 4) {
            EditText tbWeight = findViewById(R.id.tbWeight);
            EditText tbHeight = findViewById(R.id.tbHeight);

            if (String.valueOf(tbWeight.getText()).isEmpty()) {
                AlertDialog("Уведомление", "Необходимо ввести вес пользователя");
                return;
            } else if (String.valueOf(tbHeight.getText()).isEmpty()) {
                AlertDialog("Уведомление", "Необходимо ввести рост пользователя");
                return;
            } else {
                setContentView(R.layout.step_5);
                nLayout = 5;
            }
        } else if (nLayout == 5) {
            RadioGroup rgGender = findViewById(R.id.rgGender);

            if (rgGender.getCheckedRadioButtonId() == -1) {
                AlertDialog("Уведомление", "Необходимо выбрать ваш пол");
                return;
            } else {
                setContentView(R.layout.main);

                if (!selectRear)
                    findViewById(R.id.selectRear).setVisibility((View.GONE));
                if (!selectBiceps)
                    findViewById(R.id.selectBiceps).setVisibility((View.GONE));
                if (!selectTriceps)
                    findViewById(R.id.selectTriceps).setVisibility((View.GONE));
                if (!selectMuscles)
                    findViewById(R.id.selectMuscles).setVisibility((View.GONE));

                findViewById(R.id.selectRear).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://rutube.ru/video/787094f525815f62e7bcc375c99f6135/"));
                        startActivity(browserIntent);
                    }
                });

                findViewById(R.id.selectBiceps).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://rutube.ru/video/3073fdb8b2f0c0d4d299c733062ff887/"));
                        startActivity(browserIntent);
                    }
                });

                findViewById(R.id.selectTriceps).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://rutube.ru/video/98ab1d4f91c72e0f788c49e7e845cf3f/"));
                        startActivity(browserIntent);
                    }
                });

                findViewById(R.id.selectMuscles).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://rutube.ru/video/c59299b865b4f05c780785ee3ca507eb/"));
                        startActivity(browserIntent);
                    }
                });

                nLayout = 6;
            }

        }
    }

    //public void OpenUrl(View view){
    //Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http//www.google.com"));
    // startActivity(browserIntent);
    //}

    public void AlertDialog(String title, String message) {
        AlertDialog.Builder Builder = new AlertDialog.Builder(MainActivity.this);
        Builder.setTitle(title)
                .setMessage(message)
                .setCancelable(true)
                .setNegativeButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();
                    }
                });
        AlertDialog Alert = Builder.create();
        Alert.show();
    }
}