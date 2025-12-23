package com.example.pr17;

import java.util.ArrayList;

public class ItemContext {
    public static ArrayList<Item> All(){
        ArrayList<Item> Items = new ArrayList<>();
        Items.add(new Item(0,"Rebook", "club C", 10000, 0));
        Items.add(new Item(1,"Rebook", "club C", 10000, 2));
        Items.add(new Item(2,"Nike", "AirForce", 10000, 3));
        Items.add(new Item(3,"Rebook", "club C", 10000, 4));
        Items.add(new Item(4,"Rebook", "club C", 10000, 1));
        Items.add(new Item(5,"Adidas", "run", 10000, 2));
        Items.add(new Item(6,"Rebook", "club C", 10000, 3));
        Items.add(new Item(7,"Rebook", "club C", 10000, 4));
        Items.add(new Item(8,"Rebook", "club C", 10000, 0));

        return  Items;
    }
    public static  ArrayList<Item> GetByCategory(Integer idCategory){
        if(idCategory == 0) return All();
        ArrayList<Item> Items = new ArrayList<>();

        for (Item item:All())
            if(item.IdCategory.equals(idCategory))
                Items.add(item);
        return Items;
    }
}
