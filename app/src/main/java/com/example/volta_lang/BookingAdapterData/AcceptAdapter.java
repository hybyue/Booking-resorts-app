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
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class AcceptAdapter extends RecyclerView.Adapter<AcceptAdapter.MyViewHolder> {
    Context context;
    ArrayList<AcceptedBookings> acceptedBookings;
    FirebaseFirestore fStore;

    public AcceptAdapter(Context context, ArrayList<AcceptedBookings> acceptedBookings) {
        this.context = context;
        this.acceptedBookings = acceptedBookings;
        this.fStore = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public AcceptAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.accepted_adminsite, parent, false);
        return new AcceptAdapter.MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull AcceptAdapter.MyViewHolder holder, int position) {
        AcceptedBookings accept = acceptedBookings.get(position);


        Glide.with(context)
                .load(accept.imageUrl)
                .into(holder.venuePic);

        if (accept != null) {
            if (holder.userName != null){
                holder.userName.setText(accept.getUsername());
            }
            if (holder.venueName != null) {
                holder.venueName.setText(accept.getName());
            }

            if (holder.dateOfvenue != null) {

                holder.dateOfvenue.setText(accept.getDateSet());
            }
            if (holder.price != null) {
                holder.price.setText(accept.getTotalPrice());
            }
            if (holder.emailUser != null) {
                holder.emailUser.setText(accept.getUserGmail());
            }

            holder.doneBook.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    acceptBooking(accept.getUserGmail(), holder.getAdapterPosition());
                }
            });

        }

    }

    @Override
    public int getItemCount() {
        return acceptedBookings.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView venuePic;
        TextView userName, venueName, dateOfvenue, price, emailUser;
        Button doneBook;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            venuePic = itemView.findViewById(R.id.venuePics);
            userName = itemView.findViewById(R.id.userNames);
            venueName = itemView.findViewById(R.id.venueNames);
            dateOfvenue = itemView.findViewById(R.id.dateSets);
            price = itemView.findViewById(R.id.priceBook);
            emailUser = itemView.findViewById(R.id.emailUser);
            doneBook = itemView.findViewById(R.id.doneBook);

        }
    }
    private void deleteBook(String name, int position) {

        fStore.collection("AcceptedBookings")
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

        fStore.collection("BooksHistory")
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
