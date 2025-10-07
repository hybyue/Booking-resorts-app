package com.example.volta_lang.BookingAdapterData;

import android.content.Context;
import android.util.Log;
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
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class UserAcceptedAdpater extends RecyclerView.Adapter<UserAcceptedAdpater.MyViewHolder> {

    Context context;
    ArrayList<AcceptedBookings> acceptedBookings;
    FirebaseFirestore firestore;

    public UserAcceptedAdpater(Context context, ArrayList<AcceptedBookings> acceptedBookings) {
        this.context = context;
        this.acceptedBookings = acceptedBookings;
        this.firestore = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public UserAcceptedAdpater.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.accepted_usersite, parent, false);
        return new UserAcceptedAdpater.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserAcceptedAdpater.MyViewHolder holder, int position) {

        AcceptedBookings accepts = acceptedBookings.get(position);

        if (accepts != null) {


            Glide.with(context)
                    .load(accepts.imageUrl)
                    .into(holder.venuePic);


            if (holder.venueName != null) {
                holder.venueName.setText(accepts.getName());
            }
            if (holder.dateset != null) {
                holder.dateset.setText(accepts.getDateSet());
            }
            if (holder.prices != null) {
                holder.prices.setText(accepts.getTotalPrice());
            }
            if (holder.timesets != null) {
                holder.timesets.setText(accepts.getTime());
            }

            holder.doneBook.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    acceptBooking(accepts.getUserGmail(), holder.getAdapterPosition());
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return acceptedBookings.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        TextView venueName, dateset, prices, timesets;
        ImageView venuePic;
        Button doneBook;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            venueName = itemView.findViewById(R.id.venueName1);
            dateset = itemView.findViewById(R.id.dateset);
            prices = itemView.findViewById(R.id.totalPrice1);
            venuePic = itemView.findViewById(R.id.venuePic);
            timesets = itemView.findViewById(R.id.timeSets);
            doneBook = itemView.findViewById(R.id.done_button);

        }
    }
    private void deleteBook(String name, int position) {

        firestore.collection("AcceptedBookings")
                .whereEqualTo("userGmail", name)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (DocumentSnapshot document : task.getResult()) {
                                document.getReference().delete()
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                if (task.isSuccessful()) {
                                                    acceptedBookings.remove(position);
                                                    notifyDataSetChanged();
                                                } else {
                                                    Log.e("BookAdapter", "Error deleting book: " + task.getException().getMessage());
                                                }
                                            }
                                        });
                            }
                        } else {
                            Log.e("BookAdapter", "Error getting documents: ", task.getException());
                        }
                    }
                });
    }


    private void acceptBooking(String name, int position) {

        firestore.collection("BookHistory")
                .add(acceptedBookings.get(position))
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        deleteBook(name, position);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e("PendingAdapter", "Error adding accepted booking: " + e.getMessage());
                    }
                });
    }

}
