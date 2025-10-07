package com.example.volta_lang.BookingAdapterData;

import android.content.Context;
import android.text.Layout;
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

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.MyViewHolder> {
    Context context;
    ArrayList<BookOfHistory>  bookOfHistories;

    public HistoryAdapter(Context context, ArrayList<BookOfHistory> bookOfHistories) {
        this.context = context;
        this.bookOfHistories = bookOfHistories;
    }

    @NonNull
    @Override
    public HistoryAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.book_history_design, parent, false);
        return new HistoryAdapter.MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryAdapter.MyViewHolder holder, int position) {
        BookOfHistory bookss = bookOfHistories.get(position);

        Glide.with(context)
                .load(bookss.imageUrl)
                .into(holder.venuePic);

        if (bookss != null) {
            if (holder.userName != null){
                holder.userName.setText(bookss.getUsername());
            }
            if (holder.venueName != null) {
                holder.venueName.setText(bookss.getName());
            }

            if (holder.dateOfvenue != null) {

                holder.dateOfvenue.setText(bookss.getDateSet());
            }
            if (holder.price != null) {
                holder.price.setText(bookss.getTotalPrice());
            }
            if (holder.emailUser != null) {
                holder.emailUser.setText(bookss.getUserGmail());
            }
        }

    }

    @Override
    public int getItemCount() {
        return bookOfHistories.size();
    }
    public static class MyViewHolder extends RecyclerView.ViewHolder {
        private ImageView venuePic;
        private TextView userName, venueName, dateOfvenue, price, emailUser;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            venuePic = itemView.findViewById(R.id.venuePics);
            userName = itemView.findViewById(R.id.userNames);
            venueName = itemView.findViewById(R.id.venueNames);
            dateOfvenue = itemView.findViewById(R.id.dateSets);
            price = itemView.findViewById(R.id.priceBook);
            emailUser = itemView.findViewById(R.id.emailUser);

        }

    }
}
