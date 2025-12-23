package com.example.pr17;

import java.util.ArrayList;

public class CategoryContext {
    public static ArrayList<Category> All(){
        ArrayList<Category> Categorys = new ArrayList<>();
        Categorys.add(new Category(0,"Все"));
        Categorys.add(new Category(1,"Уличное"));
        Categorys.add(new Category(2,"Тенис"));
        Categorys.add(new Category(3,"Бег"));

        return Categorys;
    }
}
