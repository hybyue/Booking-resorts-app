package com.example.volta_lang.Admin;

import static com.example.volta_lang.Util.FirebaseUtil.getDocumentById;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.volta_lang.ChatSystem.ChatAdapter;
import com.example.volta_lang.ChatSystem.ChatMessageModel;
import com.example.volta_lang.ChatSystem.ChatroomModel;
import com.example.volta_lang.R;
import com.example.volta_lang.Util.AndroidUtil;
import com.example.volta_lang.Util.FirebaseUtil;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Date;

import de.hdodenhof.circleimageview.CircleImageView;

public class InboxAdmin extends AppCompatActivity {

    private ImageView send;
    private EditText message;
    private RecyclerView chatRecycler;
    ChatroomModel chatroomModel;
    DocumentReference documentReference;
    String chatroomId;
    FirebaseFirestore firestore;
    ImageView backButtons;
    ChatAdapter adminChatAdapter;
    CircleImageView profileImage;
    TextView userNamess;
    userData otherUser;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inbox_admin);

        String documentId = "FQ2LO8ggaDfWFQzJrc55T0AOVAJ2";
        documentReference = getDocumentById(documentId);

        otherUser = AndroidUtil.getUserDataOnIntent(getIntent());

        backButtons = findViewById(R.id.backButtons);
        chatRecycler = findViewById(R.id.chatRecycler);
        profileImage = findViewById(R.id.profilePic);
        userNamess = findViewById(R.id.userNamess);
        send = findViewById(R.id.send);
        message = findViewById(R.id.message);
        userNamess.setText(otherUser.getName());


        if (otherUser.getProfileImageUrl() != null && !otherUser.getProfileImageUrl().isEmpty()){
            Glide.with(InboxAdmin.this)
                    .load(otherUser.getProfileImageUrl())
                    .into(profileImage);
        }else {

            Glide.with(InboxAdmin.this)
                    .load(R.drawable.user)
                    .into(profileImage);
        }

        chatroomId = FirebaseUtil.getChatroomId(FirebaseUtil.currentUserId(), otherUser.getUserId());

        send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String messages = message.getText().toString().trim();

                if (messages.isEmpty()) {
                    return;
                }
                Toast.makeText(getApplicationContext(), "Sending...", Toast.LENGTH_SHORT).show();
                sendingMessages(messages);
            }
        });

        setRecyclerChat();
        createIdOnChatrooms();


        backButtons.setOnClickListener(v -> {
                finish();
        });

    }

    private void sendingMessages(String messages) {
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
                            Toast.makeText(getApplicationContext(), "Sent!", Toast.LENGTH_SHORT).show();
                            message.setText("");
                        }
                    }
                });

    }

    private void setRecyclerChat() {
        Query query = FirebaseUtil.getChatroomMessageReference(chatroomId)
                .orderBy("timestamp", Query.Direction.DESCENDING);

        FirestoreRecyclerOptions<ChatMessageModel> options = new FirestoreRecyclerOptions.Builder<ChatMessageModel>()
                .setQuery(query, ChatMessageModel.class).build();

        adminChatAdapter = new ChatAdapter(options, getApplicationContext());
        LinearLayoutManager manager = new LinearLayoutManager(this);
        manager.setReverseLayout(true);
        chatRecycler.setLayoutManager(manager);
        chatRecycler.setAdapter(adminChatAdapter);
        adminChatAdapter.startListening();
    }

    private void createIdOnChatrooms() {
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
        adminChatAdapter.stopListening();
    }

}