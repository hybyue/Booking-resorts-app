package com.example.volta_lang.BookingAdapterData;

import android.content.Context;
import android.media.Image;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.volta_lang.R;

import java.util.ArrayList;

public class HistoryUserAdapter extends RecyclerView.Adapter<HistoryUserAdapter.HolderUserView> {
    Context context;
    ArrayList<BookOfHistory> historyArrayList;

    public HistoryUserAdapter(Context context, ArrayList<BookOfHistory> historyArrayList) {
        this.context = context;
        this.historyArrayList = historyArrayList;
    }

    @NonNull
    @Override
    public HistoryUserAdapter.HolderUserView onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View views = LayoutInflater.from(context).inflate(R.layout.book_history_design_user, parent, false);
        return new HistoryUserAdapter.HolderUserView(views);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryUserAdapter.HolderUserView holder, int position) {

        BookOfHistory bookss = historyArrayList.get(position);

        Glide.with(context)
                .load(bookss.imageUrl)
                .into(holder.venuePic);

        if (bookss != null) {
            if (holder.venueName != null) {
                holder.venueName.setText(bookss.getName());
            }

            if (holder.dateSet != null) {

                holder.dateSet.setText(bookss.getDateSet());
            }
            if (holder.price != null) {
                holder.price.setText(bookss.getTotalPrice());
            }
        }

    }

    @Override
    public int getItemCount() {
        return historyArrayList.size();
    }

    public static class HolderUserView extends RecyclerView.ViewHolder {
        ImageView venuePic;
        TextView venueName, dateSet, timeSets, price;
        public HolderUserView(@NonNull View itemView) {
            super(itemView);

            venuePic = itemView.findViewById(R.id.venuePic);
            venueName = itemView.findViewById(R.id.venueName1);
            dateSet = itemView.findViewById(R.id.dateset);
            timeSets = itemView.findViewById(R.id.timeSets);
            price = itemView.findViewById(R.id.totalPrice1);


        }
    }
}
