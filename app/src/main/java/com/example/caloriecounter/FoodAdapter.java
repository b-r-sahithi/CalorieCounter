package com.example.caloriecounter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.VH> {

    private List<Food> items;
    private OnLongClickListener longClickListener;

    public interface OnLongClickListener {
        void onLongClick(int position);
    }

    public FoodAdapter(List<Food> items, OnLongClickListener listener) {
        this.items = items;
        this.longClickListener = listener;
    }

    public static class VH extends RecyclerView.ViewHolder {
        TextView name, cal;
        public VH(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvName);
            cal = itemView.findViewById(R.id.tvCal);
        }
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Food item = items.get(position);
        holder.name.setText(item.getName());
        holder.cal.setText(item.getCalories() + " kcal");

        holder.itemView.setOnLongClickListener(v -> {
            longClickListener.onLongClick(position);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
