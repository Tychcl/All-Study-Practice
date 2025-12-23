package com.example.pr5;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.tabs.TabLayout;

import java.io.LineNumberReader;
import java.util.Timer;
import java.util.TimerTask;

public class Main extends AppCompatActivity {

    TextView tv;
    EditText eds;
    String curTab;
    String strtime = "";
    int time = 0;
    Timer timer;
    TimerTask mTimerTask;
    boolean active = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        tv = findViewById(R.id.tv_timer);
        eds = findViewById(R.id.seconds);
        curTab = "Секундомер";
        TabLayout tabLayout = findViewById(R.id.tab);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                curTab = tab.getText().toString();
                Log.i("", curTab);
                OnClear(null);
                if(curTab.equals("Секундомер")){
                    eds.setVisibility(View.INVISIBLE);
                }
                if(curTab.equals("Таймер")){
                    eds.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
        eds.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {}

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if(s.length() != 0){
                    time = Integer.parseInt(eds.getText().toString());
                }
                else {
                    time = 0;
                }
                tv.setText(GetStringTime(time));
            }
        });
    }

    public void OnStart(View view){
        active = !active;
        if(active){
            if(curTab.equals("Таймер")) eds.setVisibility(View.INVISIBLE);
            if(timer != null){
                timer.cancel();
            }
            timer = new Timer();
            mTimerTask = new MyTimerTask();
            timer.schedule(mTimerTask, 0, 1000);
            Button button = findViewById(R.id.button);
            button.setText("стоп");
        }else {
            if(timer != null){
                timer.cancel();
            }
            timer = null;
            Button button = findViewById(R.id.button);
            button.setText("продолжить");
        }
    }

    public String GetStringTime(int t){
        String s_second = "";
        int h = t/60/60;
        int m = t/60 - (h*60);
        int s = t - (m*60) - (h*60*60);
        if(s<10) s_second = "0"+s;
        else s_second = String.valueOf(s);
        String s_min = "";
        if(m<10) s_min = "0"+m;
        else s_min = String.valueOf(m);
        String s_hour = "";
        if(h<10) s_hour = "0"+h;
        else s_hour = String.valueOf(h);
        strtime = s_hour+":"+s_min+":"+s_second;
        return strtime;
    }

    public void OnClear(View view){
        active = false;
        if(curTab.equals("Таймер")) eds.setVisibility(View.VISIBLE);
        if(timer != null){
            timer.cancel();
        }
        timer = null;
        eds.setText("");
        time = 0;
        tv.setText("00:00:00");
        Button button = findViewById(R.id.button);
        button.setText("начать");
        LinearLayout ll = findViewById(R.id.addint);
        ll.removeAllViews();
    }

    class MyTimerTask extends TimerTask{
        @Override
        public void run(){
            if(curTab.equals("Секундомер")) time++;
            if(curTab.equals("Таймер")) time--;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if(time > 0) tv.setText(GetStringTime(time));
                    else{
                        tv.setText(GetStringTime(0));
                        OnClear(null);
                    }
                }
            });
        }
    }

    public void SaveTime(View view){
        LinearLayout ll = findViewById(R.id.addint);
        TextView textview = new TextView(this);
        textview.setText(strtime);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        textview.setLayoutParams(lp);
        textview.setTextSize(TypedValue.COMPLEX_UNIT_PX,90);
        ll.addView(textview);
    }
}
