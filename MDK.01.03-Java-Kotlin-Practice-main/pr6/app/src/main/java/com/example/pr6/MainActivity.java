package com.example.pr6;

import android.os.Bundle;
import android.view.MotionEvent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.signin);
    }

    public int sx = 0;
    public int sy = 0;
    @Override
    public boolean onTouchEvent(MotionEvent e){
        switch(e.getAction()){
            case MotionEvent.ACTION_DOWN:
                sx = (int)e.getX();
                sy = (int)e.getY();
                break;
            case MotionEvent.ACTION_UP:
                if(Math.abs((int)e.getX() - sx ) > 50){
                    if(sx<(int)e.getX()){
                        setContentView(R.layout.signin);
                    }
                    if(sx>(int)e.getX()){
                        setContentView(R.layout.regin);
                    }
                }
                if(Math.abs((int)e.getY() - sy ) > 100){
                    if(sx<(int)e.getX()){
                        setContentView(R.layout.forgot);
                    }
                }
        }
        return false;
    }
}