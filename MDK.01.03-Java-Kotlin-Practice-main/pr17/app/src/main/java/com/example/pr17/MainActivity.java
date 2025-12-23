package com.example.pr17;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    public static MainActivity init;
    public Context context;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        context = this;
        init = this;

        ArrayList<Category> Categorys = CategoryContext.All();
        ArrayList<Item> Items = ItemContext.All();

        RecyclerView CategoryList = findViewById(R.id.category_list);
        RecyclerView CardList = findViewById(R.id.card_list);

        CategoryAdapter CategoryAdapter = new CategoryAdapter(this, Categorys,Click);
        CategoryList.setAdapter(CategoryAdapter);

        ItemsAdapter ItemAdapter = new ItemsAdapter(this, Items);
        CardList.setAdapter(ItemAdapter);

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        MenuNavigation fragment = new MenuNavigation();
        ft.add(R.id.menu_navigation,fragment);
        ft.commit();
    }
    public void OpenPopularView(View view){
        Intent newIntent = new Intent(this, PopularActivity.class);
        newIntent.putExtra("Category",-1);
        startActivity(newIntent);
    }
    iOnClickInterface Click = new iOnClickInterface() {
        @Override
        public void setClick(View view, int position) {
            Intent newIntent = new Intent(context, PopularActivity.class);
            newIntent.putExtra("Category", position);
            startActivity(newIntent);
        }
    };
}