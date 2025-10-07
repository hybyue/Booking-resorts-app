package com.example.volta_lang.User;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import com.example.volta_lang.BookingAdapterData.BookOfHistory;
import com.example.volta_lang.BookingAdapterData.HistoryAdapter;
import com.example.volta_lang.BookingAdapterData.HistoryUserAdapter;
import com.example.volta_lang.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class BookHistory extends AppCompatActivity {


    private ImageView exitKo;
    private RecyclerView recyclerView;
    ArrayList<BookOfHistory>  historyArrayList = new ArrayList<>();
    HistoryUserAdapter adapter;
    FirebaseFirestore fStore;
    private Button clear;

    FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_history2);

        exitKo = findViewById(R.id.exitKo);
        recyclerView = findViewById(R.id.histories);
        fAuth = FirebaseAuth.getInstance();
        fStore=FirebaseFirestore.getInstance();
        recyclerView.setHasFixedSize(false);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        recyclerView.setLayoutManager(layoutManager);

        adapter = new HistoryUserAdapter(BookHistory.this, historyArrayList);

        recyclerView.setAdapter(adapter);

        BookOfTheUser();
        clear= findViewById(R.id.clear);

        clear.setOnClickListener(v -> {
            clearTheDoneItemBook();
        });




        exitKo.setOnClickListener(v -> finish());

    }
    private void clearTheDoneItemBook() {
        fStore.collection("BookHistory")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Data retrieval successful
                        for (DocumentSnapshot document : task.getResult()) {
                            document.getReference().delete();
                        }
                        // Notify the user or perform any other action after deletion
                        Log.d("Firestore", "BookHistory collection deleted successfully");
                        // You can also refresh the adapter or perform other actions
                        historyArrayList.clear();
                        adapter.notifyDataSetChanged();
                        findViewById(R.id.empty_history).setVisibility(View.VISIBLE);
                    } else {
                        // Handle the error
                        Exception exception = task.getException();
                        if (exception != null) {
                            Log.e("Firestore", "Error deleting BookHistory collection: " + exception.getMessage());
                        }
                    }
                });
    }

    private void BookOfTheUser() {
        String currentUserEmail = fAuth.getCurrentUser().getEmail();

        fStore.collection("BookHistory")
                .whereEqualTo("userGmail", currentUserEmail)  // Change "userId" to "userGmail"
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            // Data retrieval successful
                            QuerySnapshot querySnapshot = task.getResult();
                            if (querySnapshot != null) {
                                historyArrayList.clear();
                                for (DocumentSnapshot documentSnapshot : querySnapshot.getDocuments()) {
                                    BookOfHistory booked = documentSnapshot.toObject(BookOfHistory.class);
                                    historyArrayList.add(booked);
                                }
                                adapter.notifyDataSetChanged();
                                if (!historyArrayList.isEmpty()) {
                                    findViewById(R.id.empty_history).setVisibility(View.INVISIBLE);
                                } else {
                                    findViewById(R.id.empty_history).setVisibility(View.VISIBLE);
                                }

                                Log.d("Firestore", "BookOfUser data retrieval successful");
                            } else {
                                Log.e("Firestore", "QuerySnapshot is null");
                            }
                        } else {
                            // Handle the error
                            Exception exception = task.getException();
                            if (exception != null) {
                                Log.e("Firestore", "Error getting BookOfUser data: " + exception.getMessage());
                            }
                        }
                    }
                });
    }
}