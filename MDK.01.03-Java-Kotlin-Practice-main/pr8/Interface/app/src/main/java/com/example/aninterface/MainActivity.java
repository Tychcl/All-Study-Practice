package com.example.aninterface;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MultiAutoCompleteTextView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    public int IdNoteEdit = -1;
    public String Path = Environment.getExternalStorageDirectory().toString()+"/notes";

    public List<Notes> AllNotes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        OnLoad();
    }
    public void OnAddNote(View view){

        if(view.getTag() != null)
            IdNoteEdit = (int)view.getTag();
        else
            IdNoteEdit = -1;

        setContentView(R.layout.activity_note);

        if (IdNoteEdit != -1){
            EditText etName = findViewById(R.id.etName);
            MultiAutoCompleteTextView etText = findViewById(R.id.etText);

            etName.setText(AllNotes.get(IdNoteEdit).name);
            etText.setText(AllNotes.get(IdNoteEdit).text);
        }


    }

    public void DelNote(View view){
        int Id = (int)view.getTag();
        AllNotes.remove(Id);
        setContentView(R.layout.activity_main);
        OnLoad();
    }

    public void AddNote(View view){
        EditText etName = findViewById(R.id.etName);
        MultiAutoCompleteTextView etText = findViewById(R.id.etText);

        if (IdNoteEdit == -1){
            Notes newNote = new Notes();
            newNote.name = etName.getText().toString();
            newNote.text = etText.getText().toString();
            newNote.date = new SimpleDateFormat("dd.MM.yyyy").format(new Date());

            AllNotes.add(newNote);
        } else {
            AllNotes.get(IdNoteEdit).name = etName.getText().toString();
            AllNotes.get(IdNoteEdit).text = etText.getText().toString();
            AllNotes.get(IdNoteEdit).date = new SimpleDateFormat("dd.MM.yyyy").format(new Date());
        }

        setContentView(R.layout.activity_main);
        OnLoad();
    }



    public void OnLoad(){
        LinearLayout llParent = findViewById(R.id.llParent);
        llParent.removeAllViews();
        System.out.println((AllNotes.size()));
        for(int iNote = 0; iNote < AllNotes.size(); iNote ++){
            LinearLayout LL = new LinearLayout(this);
            LL.setOrientation(LinearLayout.HORIZONTAL);
            RelativeLayout.LayoutParams Params = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            LL.setLayoutParams(Params);
            LL.setTag(iNote);
            LL.setOnClickListener(this::OnAddNote);

            ImageView Logo = new ImageView(this);
            RelativeLayout.LayoutParams LogoParams = new RelativeLayout.LayoutParams(150, 150);
            Logo.setLayoutParams(LogoParams);
            Logo.setImageResource(R.drawable.icon);
            Logo.setPadding(20,20,20,20);

            LinearLayout LL_Vertical = new LinearLayout(this);
            RelativeLayout.LayoutParams VerParams = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            LL_Vertical.setLayoutParams(VerParams);
            LL_Vertical.setOrientation(LinearLayout.VERTICAL);

            TextView tvName = new TextView(this);
            tvName.setText(AllNotes.get(iNote).name);
            RelativeLayout.LayoutParams tvParams = new RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.WRAP_CONTENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT
            );
            tvName.setLayoutParams(tvParams);
            tvName.setTextColor(Color.BLACK);
            tvName.setTextSize(18);

            TextView tvDate = new TextView(this);
            tvDate.setText(AllNotes.get(iNote).date);
            tvDate.setLayoutParams(tvParams);
            tvDate.setTextColor(Color.GRAY);

            ImageView del = new ImageView(this);
            del.setTag(iNote);
            RelativeLayout.LayoutParams DelParams = new RelativeLayout.LayoutParams(
                    150,
                    150);
            del.setLayoutParams(DelParams);
            del.setImageResource(R.drawable.del);
            del.setPadding(20,20,20,20);
            del.setScaleType(ImageView.ScaleType.FIT_END);

            llParent.addView(LL);
            LL.addView(Logo);
            LL.addView(LL_Vertical);
            LL.addView(del);
            LL_Vertical.addView(tvName);
            LL_Vertical.addView(tvDate);
            del.setOnClickListener(this::DelNote);
        }
    }
}