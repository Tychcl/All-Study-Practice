package com.example.pr9;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    public boolean active = false;
    private SensorManager sm;

    int count = 0;
    TextView tv;
    TextView kk;
    ProgressBar pb;
    Long lastUpd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tv = findViewById(R.id.textView2);
        tv.setText(String.valueOf(count));
        kk = findViewById(R.id.kk);
        pb = findViewById(R.id.progressBar);
        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        sm.registerListener((SensorEventListener) this, sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_FASTEST);
        lastUpd = System.currentTimeMillis();
    }

    @Override
    protected void onResume(){
        super.onResume();
        sm.registerListener((SensorEventListener) this, sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_FASTEST);
        lastUpd = System.currentTimeMillis();
    }

    @Override
    protected void onPause(){
        super.onPause();
        sm.unregisterListener((SensorEventListener) this);
    }

    public void onstop(View view){
        active = !active;
        Button b = findViewById(R.id.button);
        if(active){
            b.setText("ПАУЗА");

        }
        else {
            b.setText("ВОЗОБНОВИТЬ");
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if(event.sensor.getType() == Sensor.TYPE_ACCELEROMETER){
            float[] v = event.values;
            float x = v[0];
            float y = v[1];
            float z = v[2];

            float a = (x*x+y*y+z*z)/(SensorManager.GRAVITY_EARTH*SensorManager.GRAVITY_EARTH);
            long time = System.currentTimeMillis();
            if(a>=2){
                if(time-lastUpd<200 | !active){
                    return;
                }

                lastUpd=time;
                count++;
                pb.setProgress(count);
                kk.setText(String.valueOf(Math.round(count*0.04)));
                tv.setText(String.valueOf(count));
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }
}