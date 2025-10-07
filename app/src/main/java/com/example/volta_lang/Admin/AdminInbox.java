package com.example.volta_lang.Admin;

import static java.security.AccessController.getContext;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import com.example.volta_lang.ChatSystem.ChatroomModel;
import com.example.volta_lang.ChatSystem.MessagesOfUserAdapter;
import com.example.volta_lang.Login.LoginActivity;
import com.example.volta_lang.R;
import com.example.volta_lang.User.BookingActivity;
import com.example.volta_lang.Util.FirebaseUtil;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.Query;

public class AdminInbox extends AppCompatActivity {


    private RecyclerView messagesUser;
    private MessagesOfUserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_inbox);

        messagesUser = findViewById(R.id.message_of_userRecycler);




        BottomNavigationView bottomNavigationView1 = findViewById(R.id.bottomNavigationView1);
        bottomNavigationView1.setSelectedItemId(R.id.inbox);
        bottomNavigationView1.setOnItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem items) {
                if (items.getItemId() == R.id.home) {
                    startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (items.getItemId() == R.id.info) {
                    startActivity(new Intent(getApplicationContext(), UserInfoActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (items.getItemId() == R.id.inbox) {
                     return true;
                } else {
                    throw new IllegalStateException("Unexpected value: " + items.getItemId());
                }
            }
        });


        setUpTheRecyclerMessages();


    }

     void setUpTheRecyclerMessages() {
         Query query = FirebaseUtil.allChatroomReference()
                 .orderBy("lastMessageTimestamp", Query.Direction.DESCENDING);

         FirestoreRecyclerOptions<ChatroomModel> options = new FirestoreRecyclerOptions.Builder<ChatroomModel>()
                 .setQuery(query, ChatroomModel.class).build();

         adapter = new MessagesOfUserAdapter(options, this);
         messagesUser.setLayoutManager(new LinearLayoutManager(this));
         messagesUser.setAdapter(adapter);
         adapter.startListening();
    }
    @Override
    public void onStart(){
        super.onStart();
        if (adapter!=null)
            adapter.startListening();
    }

    @Override
    public void onStop(){
        super.onStop();
        if (adapter!=null)
            adapter.stopListening();
    }

    @Override
    public void onResume(){
        super.onResume();
        if (adapter!=null)
            adapter.notifyDataSetChanged();
    }


}