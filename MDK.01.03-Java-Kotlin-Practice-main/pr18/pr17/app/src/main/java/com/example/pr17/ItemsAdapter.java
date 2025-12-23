package com.example.pr17;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ItemsAdapter extends RecyclerView.Adapter<ItemsAdapter.ViewHolder> {
    public iOnClickInterface AddBasket;
    private LayoutInflater Inflater;
    private List<Item> Items;
    ItemsAdapter(Context context, List<Item> items, iOnClickInterface addBasket){
        Inflater = LayoutInflater.from(context);
        Items = items;
        AddBasket = addBasket;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = Inflater.inflate(R.layout.item_card,parent,false);
        return  new ItemsAdapter.ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Item Item = Items.get(position);
        holder.TvName.setText(Item.Name);
        holder.TvPrice.setText("$"+String.valueOf(Item.Price));
        holder.TvModell.setText(Item.Modell);
        holder.btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AddBasket.setClick(v,Item.Id);
            }
        });
    }
    @Override
    public int getItemCount(){
        return Items.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder{
        final TextView TvName, TvModell, TvPrice;
        public LinearLayout btnAdd;
        ViewHolder(View view){
            super(view);
            TvName = view.findViewById(R.id.tv_name);
            TvModell = view.findViewById(R.id.tv_modell);
            TvPrice = view.findViewById(R.id.tv_price);
            btnAdd = view.findViewById(R.id.btnAdd);
        }
    }
}
