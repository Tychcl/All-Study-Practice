package com.example.pr7;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    public String Login,Password;
    public int sx,sy;
    public List<User> AllUsers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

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
                        setContentView(R.layout.activity_main);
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

    public class GetUser extends AsyncTask<Void,Void,Void> {
        String body;

        @Override
        protected Void doInBackground(Void... params) {
            Document doc = null;
            try {
                doc = Jsoup.connect("http://192.168.220.1:81/index.php?login="+Login+"&password="+Password).get();
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (doc != null) {
                body = doc.text();
            } else {
                body = "Ошибка!";
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void r){
            super.onPostExecute(r);
            if(body.isEmpty()) return;
            try{
                    JSONArray ja = new JSONArray(body);
                    AllUsers.clear();
                    for (int i=0; i<ja.length(); i++){
                        JSONObject jr = ja.getJSONObject(i);
                        User user = new User();
                        user.setId(jr.getString("id"));
                        user.setLogin(jr.getString("login"));
                        user.setPassword(jr.getString("password"));
                        AllUsers.add(user);
                    }
                    if(!AllUsers.isEmpty()){
                        Common.AlertDialog("Авторизация","Пользователь авторизован",MainActivity.this);
                    }
                    else  Common.AlertDialog("Авторизация","Не найден",MainActivity.this);
            } catch (JSONException e){
                e.printStackTrace();
            }
        }
    }

    public void onSingIn(View view){
        EditText tvlogin = findViewById(R.id.login);
        Login = tvlogin.getText().toString();
        EditText tvpwd = findViewById(R.id.pwd);
        Password = tvpwd.getText().toString();
        GetUser gdu = new GetUser();
        gdu.execute();
    }

    public class SetDataUser extends AsyncTask<Void,Void,Void> {
        String body;
        @Override
        protected Void doInBackground(Void... params) {
            Document doc = null;
            try {
                doc = Jsoup.connect("http://192.168.220.1:81/regin.php?login="+Login+"&password="+Password).get();
            } catch (IOException e) {
                e.printStackTrace();
            }
            if(doc != null){
                body = doc.text();
            }
            else {
                body = "Ошибка!";
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void r){
            super.onPostExecute(r);
            if(!body.isEmpty()){
                if(body.contains("0")) Common.AlertDialog("Авторизация","Уже есть",MainActivity.this);
                else if(body.contains("1")) Common.AlertDialog("Авторизация","Зарегестрирован", MainActivity.this);
            } else Common.AlertDialog("Авторизация","Ошибка", MainActivity.this);
        }
    }

    public void onRegistration(View view){
        TextView tl = findViewById(R.id.login);
        TextView tpwd = findViewById(R.id.pwd);
        TextView tpwd2 = findViewById(R.id.pwdrepeat);

        String pwd = tpwd.getText().toString();
        if(pwd.equals(tpwd2.getText().toString())){
            Login = tl.getText().toString();
            Password = pwd;

            SetDataUser sdu = new SetDataUser();
            sdu.execute();
        }else Common.AlertDialog("Регитсрация", "Пароли не совпадают", MainActivity.this);

    }
}