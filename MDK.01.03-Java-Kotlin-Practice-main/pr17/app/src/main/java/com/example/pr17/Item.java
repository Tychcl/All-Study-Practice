package com.example.pr17;

public class Item {
    public Integer Id;
    public String Name;
    public String Modell;
    public Integer Price;
    public Integer IdCategory;

    public Item(Integer id, String name,
                String modell, Integer price,
                Integer idCategory){
        Id = id;
        Name = name;
        Modell = modell;
        Price = price;
        IdCategory = idCategory;
    }
}
