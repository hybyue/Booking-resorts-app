package com.example.volta_lang.User;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.volta_lang.BookingAdapterData.AcceptedBookings;
import com.example.volta_lang.BookingAdapterData.BookAdapter;
import com.example.volta_lang.BookingAdapterData.BookOfUser;
import com.example.volta_lang.BookingAdapterData.UserAcceptedAdpater;
import com.example.volta_lang.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Map;

public class BookingActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    BookAdapter bookAdapter;
    ArrayList<BookOfUser> bookOfUsers;

    RecyclerView bookAccepted;
    UserAcceptedAdpater userAcceptAdapter;
    ArrayList<AcceptedBookings> acceptedBookings;
    TextView textView47;

    FirebaseFirestore firestore;
    FirebaseAuth fAuth;

    String userID;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        firestore = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerBook);
        recyclerView.setHasFixedSize(false);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        fAuth = FirebaseAuth.getInstance();
        textView47= findViewById(R.id.textView47);

        bookOfUsers = new ArrayList<>();
        bookAdapter = new BookAdapter(BookingActivity.this, bookOfUsers, findViewById(android.R.id.content));
        recyclerView.setAdapter(bookAdapter);

        VenueListener();

        bookAccepted = findViewById(R.id.recyclerAccept);
        bookAccepted.setHasFixedSize(false);
        bookAccepted.setLayoutManager(new LinearLayoutManager(this));

        acceptedBookings = new ArrayList<>();
        userAcceptAdapter = new UserAcceptedAdpater(BookingActivity.this, acceptedBookings);
        bookAccepted.setAdapter(userAcceptAdapter);

        AcceptedByAdmin();

        userID = fAuth.getCurrentUser().getUid();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.booking1);
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.home1) {
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (item.getItemId() == R.id.location1) {
                    startActivity(new Intent(getApplicationContext(), LocationActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (item.getItemId() == R.id.booking1) {
                    return true;
                } else if (item.getItemId() == R.id.inbox1) {
                    startActivity(new Intent(getApplicationContext(), InboxActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else {
                    throw new IllegalStateException("Unexpected value: " + item.getItemId());
                }
            }
        });


    }


    private void AcceptedByAdmin() {
        String currentuser = fAuth.getCurrentUser().getUid();

        firestore.collection("AcceptedBookings")
                .whereEqualTo("userUid", currentuser)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            acceptedBookings.clear();
                            for (DocumentSnapshot documentSnapshot : task.getResult().getDocuments()) {
                                AcceptedBookings accept = documentSnapshot.toObject(AcceptedBookings.class);
                                acceptedBookings.add(accept);
                            }
                            userAcceptAdapter.notifyDataSetChanged();
                            if(!acceptedBookings.isEmpty()){
                                textView47.setText("Book Accepted");
                            }else {
                                textView47.setText("Book Pending");
                            }
                        } else {
                            Log.e("TAG", "Error fetching pending bookings: " + task.getException().getMessage());
                            Toast.makeText(BookingActivity.this, "Error fetching pending bookings", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
    private void VenueListener() {
        String currentUserUid = fAuth.getCurrentUser().getUid();

        firestore.collection("BookOfUser")
                .whereEqualTo("userUid", currentUserUid)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            bookOfUsers.clear();
                            for (DocumentSnapshot documentSnapshot : task.getResult().getDocuments()) {
                                BookOfUser booked = documentSnapshot.toObject(BookOfUser.class);
                                bookOfUsers.add(booked);
                            }
                            bookAdapter.notifyDataSetChanged();
                            updateVenueViewsVisibility();
                        } else {
                            Log.e("TAG", "Error fetching pending bookings: " + task.getException().getMessage());
                            Toast.makeText(BookingActivity.this, "Error fetching pending bookings", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void updateVenueViewsVisibility() {
        if (!bookOfUsers.isEmpty()) {
            findViewById(R.id.emptyBook).setVisibility(View.INVISIBLE);
        } else {
            textView47.setText("Book Pending");
            findViewById(R.id.emptyBook).setVisibility(View.VISIBLE);
        }
    }



}
