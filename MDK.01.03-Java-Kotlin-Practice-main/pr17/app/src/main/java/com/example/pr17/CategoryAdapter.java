package com.example.pr17;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
    public iOnClickInterface OnClickInterface;
    public  final LayoutInflater Inflater;
    public  final List<Category> Categorys;
    public Drawable BackgroundSelect;

    CategoryAdapter(Context context, List<Category> categorys, iOnClickInterface onClickInterface){
        Inflater = LayoutInflater.from(context);
        Categorys = categorys;
        BackgroundSelect = ContextCompat.getDrawable(context, R.drawable.item_category_background);
        OnClickInterface = onClickInterface;
    }

    @Override
    public  CategoryAdapter.ViewHolder  onCreateViewHolder(ViewGroup parent, int ViewType){
        View view = Inflater.inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(CategoryAdapter.ViewHolder holder, int position){
        Category Category = Categorys.get(position);
        holder.tvName.setText(Category.Name);
        holder.parent.setOnClickListener(new View.OnClickListener(){
            @Override
                    public void onClick(View view){
                OnClickInterface.setClick(holder.parent, position);
            }
        });
        if(Category.Active){
            holder.parent.setBackground(BackgroundSelect);
            holder.tvName.setTextColor(Color.WHITE);
        }
    }
    @Override
    public int getItemCount(){
        return Categorys.size();
    }
    public static  class ViewHolder extends  RecyclerView.ViewHolder{
        public ConstraintLayout parent;
        public TextView tvName;
        ViewHolder(View view){
            super(view);
            parent = view.findViewById(R.id.parent);
            tvName = view.findViewById(R.id.tv_name);
        }
    }
}







































