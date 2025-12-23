package com.example.pr17;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class BasketAdapter extends RecyclerView.Adapter<BasketAdapter.ViewHolder> {
    public iOnClickInterface Delete, Cost;
    public LayoutInflater Inflater;
    public ArrayList<Basket> BasketItems;
    public BasketAdapter(Context context, ArrayList<Basket> basketItems,
                         iOnClickInterface delete, iOnClickInterface cost){
        Inflater = LayoutInflater.from(context);
        BasketItems = basketItems;
        Delete = delete;
        Cost = cost;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = Inflater.inflate(R.layout.item_basket,parent,false);
        return  new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Basket Item = BasketItems.get(position);

        holder.tvName.setText(Item.Item.Name);
        holder.tvPrice.setText("$" + String.valueOf(Item.Item.Price));
        holder.tvCount.setText(String.valueOf(Item.Count));

        holder.btnPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Item.Count++;
                holder.tvCount.setText(String.valueOf(Item.Count));
                Cost.setClick(v,position);
            }
        });
        holder.btnMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Item.Count--;
                holder.tvCount.setText(String.valueOf(Item.Count));
                Cost.setClick(v,position);
            }
        });
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Delete.setClick(v,position);
                Cost.setClick(v,position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return BasketItems.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder{
       public TextView tvName, tvPrice,tvCount;
       public ImageView btnPlus, btnMinus;
       public LinearLayout btnDelete;

       ViewHolder(View view){
           super(view);
           tvName = view.findViewById(R.id.tv_name);
           tvPrice= view.findViewById(R.id.tv_price);
           tvCount = view.findViewById(R.id.tv_count);
           btnPlus = view.findViewById(R.id.btnPlus);
           btnMinus = view.findViewById(R.id.btnMinus);
           btnDelete = view.findViewById(R.id.ll_delete);
       }

   }






}
