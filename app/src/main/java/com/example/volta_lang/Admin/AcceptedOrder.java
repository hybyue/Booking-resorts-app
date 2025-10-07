package com.example.volta_lang.Admin;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.volta_lang.BookingAdapterData.AcceptAdapter;
import com.example.volta_lang.BookingAdapterData.AcceptedBookings;
import com.example.volta_lang.BookingAdapterData.BookOfUser;
import com.example.volta_lang.BookingAdapterData.PendingAdapter;
import com.example.volta_lang.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseError;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class AcceptedOrder extends AppCompatActivity {
    private RecyclerView accepted_orders;
    ArrayList<AcceptedBookings> acceptedBookings = new ArrayList<>();
    AcceptAdapter acceptAdapter;
    FirebaseFirestore fStore;
    ImageView exit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accepted_order);


        fStore = FirebaseFirestore.getInstance();

        accepted_orders = findViewById(R.id.acceptedOrders);
        accepted_orders.setHasFixedSize(false);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        accepted_orders.setLayoutManager(layoutManager);

        acceptAdapter = new AcceptAdapter(AcceptedOrder.this, acceptedBookings);

        accepted_orders.setAdapter(acceptAdapter);

        AcceptedViews();

        exit = findViewById(R.id.imageView8);
        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }

    private void AcceptedViews() {
        fStore.collection("AcceptedBookings").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    acceptedBookings.clear();
                    Date currentDate = new Date();

                    for (DocumentSnapshot documentSnapshot : task.getResult().getDocuments()) {
                        AcceptedBookings booked = documentSnapshot.toObject(AcceptedBookings.class);

                        if (booked != null && booked.getDateSet() != null) {
                            Date dateSet = convertStringToDate(booked.getDateSet());

                            if (dateSet != null && dateSet.before(currentDate)) {
                                deleteExpiredBooking(documentSnapshot.getId());
                                continue;
                            }
                        }

                        // Add the booking to the list
                        acceptedBookings.add(booked);
                    }
                    acceptAdapter.notifyDataSetChanged();

                    if (acceptedBookings.isEmpty()){
                        findViewById(R.id.empt_active).setVisibility(View.VISIBLE);
                    }else{
                        findViewById(R.id.empt_active).setVisibility(View.INVISIBLE);
                    }
                } else {
                    Toast.makeText(AcceptedOrder.this, "Error fetching bookings: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void deleteExpiredBooking(String documentId) {
        fStore.collection("AcceptedBookings").document(documentId)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d("AcceptedOrder", "Expired booking deleted successfully");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e("AcceptedOrder", "Error deleting expired booking: " + e.getMessage());
                    }
                });
    }


    // Method to convert dateSet string to Date object
    private Date convertStringToDate(String dateSetString) {
        // Example date format, adjust according to your date format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        try {
            return dateFormat.parse(dateSetString);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }



}