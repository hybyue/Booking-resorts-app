package com.example.volta_lang.Admin;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.volta_lang.Login.LoginActivity;
import com.example.volta_lang.R;
import com.example.volta_lang.User.BookingActivity;
import com.example.volta_lang.User.InboxActivity;
import com.example.volta_lang.User.LocationActivity;
import com.example.volta_lang.User.MainActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import de.hdodenhof.circleimageview.CircleImageView;

public class HomeActivity extends AppCompatActivity {

    CardView cardView;
    CardView activeBook, cardV;
    private CircleImageView profilePic;
    private TextView profileName, totalPending, totalActive, totalHistory;
    private FirebaseFirestore fStore;
    private String userID;

    FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);


        profilePic = findViewById(R.id.profilePic);
        profilePic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), ProfileAdmin.class));
            }
        });

        profileName = findViewById(R.id.profileName);
        profileName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), ProfileAdmin.class));
            }
        });


        cardView = findViewById(R.id.cardView3);
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), AcceptOrderActivity.class));
            }
        });

        activeBook = findViewById(R.id.activeBook);
        activeBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), AcceptedOrder.class));
            }
        });

        cardV = findViewById(R.id.cardV);
        cardV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), BookHistory.class));
            }
        });


        BottomNavigationView bottomNavigationView1 = findViewById(R.id.bottomNavigationView1);
        bottomNavigationView1.setSelectedItemId(R.id.home);
        bottomNavigationView1.setOnItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem items) {
                if (items.getItemId() == R.id.home) {
                    return true;
                } else if (items.getItemId() == R.id.info) {
                    startActivity(new Intent(getApplicationContext(), UserInfoActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (items.getItemId() == R.id.inbox) {
                    startActivity(new Intent(getApplicationContext(), AdminInbox.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else {
                    throw new IllegalStateException("Unexpected value: " + items.getItemId());
                }
            }
        });
        fAuth = FirebaseAuth.getInstance();
        userID = fAuth.getCurrentUser().getUid();

        fStore = FirebaseFirestore.getInstance();

        DocumentReference documentReference = fStore.collection("users").document(userID);
        documentReference.addSnapshotListener(this, new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot documentSnapshot, @Nullable FirebaseFirestoreException error) {

                profileName.setText(documentSnapshot.getString("name"));
                String imageUrl = documentSnapshot.getString("profileImageUrl");

                if (imageUrl != null && !imageUrl.isEmpty()) {
                    Glide.with(HomeActivity.this)
                            .load(imageUrl)
                            .into(profilePic);

                }
            }
        });


        totalPending = findViewById(R.id.totalPending);

        CountTheTotalPending();

        totalActive = findViewById(R.id.totalActive);

        CountTheTotalActive();

        totalHistory = findViewById(R.id.totalHistory);

        CountTheTotalHistory();


    }



    private void CountTheTotalPending() {
        fStore.collection("BookOfUser").addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.e(TAG, "Error getting documents: ", error);
                }

                if (value != null) {
                    int count = value.size();
                    totalPending.setText(String.valueOf(count));
                    Log.d(TAG, "Total pending count: " + count);
                }
            }
        });
    }

    private void CountTheTotalActive() {
        fStore.collection("AcceptedBookings").addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.e(TAG, "Error getting documents: ", error);
                }

                if (value != null) {
                    int count = value.size();
                    totalActive.setText(String.valueOf(count));
                    Log.d(TAG, "Total pending count: " + count);
                }
            }
        });
    }

    private void CountTheTotalHistory() {
        fStore.collection("BookHistory").addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.e(TAG, "Error getting documents: ", error);
                    return;
                }

                if (value != null) {
                    int count = value.size();
                    totalHistory.setText(String.valueOf(count));
                    Log.d(TAG, "Total pending count: " + count);
                }
            }
        });
    }
}



