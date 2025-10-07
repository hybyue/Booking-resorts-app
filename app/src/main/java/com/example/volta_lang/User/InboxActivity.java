package com.example.volta_lang.User;

import static com.example.volta_lang.Util.FirebaseUtil.getDocumentById;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.volta_lang.ChatSystem.ChatAdapter;
import com.example.volta_lang.ChatSystem.ChatMessageModel;
import com.example.volta_lang.ChatSystem.ChatroomModel;
import com.example.volta_lang.Util.FirebaseUtil;
import com.example.volta_lang.R;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Date;

import de.hdodenhof.circleimageview.CircleImageView;

public class InboxActivity extends AppCompatActivity {

    private ImageView send;
    private EditText message;
    private TextView ownerName;
    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;
    String chatroomId;
    ChatroomModel chatroomModel;
    DocumentReference documentReference;
    RecyclerView chatRecycler;
    ChatAdapter userChatAdapter;
    private CircleImageView circleImageView;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inbox);

        firestore = FirebaseFirestore.getInstance();

        String documentId = "FQ2LO8ggaDfWFQzJrc55T0AOVAJ2";
         documentReference = getDocumentById(documentId);

        chatRecycler = findViewById(R.id.chatRecycler);
        send = findViewById(R.id.send);
        message = findViewById(R.id.message);

        circleImageView = findViewById(R.id.profilePic);
        ownerName = findViewById(R.id.userNamess);

        DocumentReference documentReference = firestore.collection("users").document(documentId);
        documentReference.addSnapshotListener(this, new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot documentSnapshot, @Nullable FirebaseFirestoreException error) {
                if (documentSnapshot != null && documentSnapshot.exists()) {
                    ownerName.setText(documentSnapshot.getString("name"));
                    String imageUrl = documentSnapshot.getString("profileImageUrl");

                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(InboxActivity.this)
                                .load(imageUrl)
                                .into(circleImageView);
                    }
                }
            }
        });

        firebaseAuth = FirebaseAuth.getInstance();
        chatroomId = FirebaseUtil.getChatroomId(FirebaseUtil.currentUserId(), documentReference.getId());



        send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String messages = message.getText().toString().trim();

                if (messages.isEmpty()) {
                    return;
                }
                Toast.makeText(InboxActivity.this, "Sending...", Toast.LENGTH_SHORT).show();
                    sendMessageOnAdmin(messages);
            }
        });

        createIdOnChatrooms();
        setRecyclerChat();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.inbox1);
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
                    startActivity(new Intent(getApplicationContext(), BookingActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (item.getItemId() == R.id.inbox1) {
                    return true;
                } else {
                    throw new IllegalStateException("Unexpected value: " + item.getItemId());
                }
            }
        });

    }

     void setRecyclerChat() {
         Query query = FirebaseUtil.getChatroomMessageReference(chatroomId)
                 .orderBy("timestamp", Query.Direction.DESCENDING);

         FirestoreRecyclerOptions<ChatMessageModel> options = new FirestoreRecyclerOptions.Builder<ChatMessageModel>()
                 .setQuery(query, ChatMessageModel.class).build();

         userChatAdapter = new ChatAdapter(options, getApplicationContext());
         LinearLayoutManager manager = new LinearLayoutManager(this);
         manager.setReverseLayout(true);
         chatRecycler.setLayoutManager(manager);
         chatRecycler.setAdapter(userChatAdapter);
         userChatAdapter.startListening();

    }

    void sendMessageOnAdmin(String messages) {

        chatroomModel.setLastMessageTimestamp(new Timestamp(new Date().getTime()));
        chatroomModel.setLastMessageSenderId(FirebaseUtil.currentUserId());
        chatroomModel.setLastUserMessage(messages);
        FirebaseUtil.getChatroomReference(chatroomId).set(chatroomModel);

        ChatMessageModel chatMessageModel = new ChatMessageModel(messages, FirebaseUtil.currentUserId(), com.google.firebase.Timestamp.now());

        FirebaseUtil.getChatroomMessageReference(chatroomId).add(chatMessageModel)
                .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentReference> task) {
                        if (task.isSuccessful()){
                            Toast.makeText(InboxActivity.this, "Sent!", Toast.LENGTH_SHORT).show();
                            message.setText("");
                        }
                    }
                });

    }

     void createIdOnChatrooms() {
        FirebaseUtil.getChatroomReference(chatroomId).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()){
                    chatroomModel = task.getResult().toObject(ChatroomModel.class);
                    if (chatroomModel == null){
                        chatroomModel = new ChatroomModel(chatroomId, Arrays.asList(FirebaseUtil.currentUserId(), documentReference.getId()), new Timestamp(new Date().getTime()), "");
                        FirebaseUtil.getChatroomReference(chatroomId).set(chatroomModel);
                    }
                }
            }
        });
    }


    @Override
    protected void onStop() {
        super.onStop();
        userChatAdapter.stopListening();
    }


}

