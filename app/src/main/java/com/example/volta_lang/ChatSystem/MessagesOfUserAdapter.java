package com.example.volta_lang.ChatSystem;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.volta_lang.Admin.InboxAdmin;
import com.example.volta_lang.Admin.userData;
import com.example.volta_lang.R;
import com.example.volta_lang.Util.AndroidUtil;
import com.example.volta_lang.Util.FirebaseUtil;
import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;

import de.hdodenhof.circleimageview.CircleImageView;

public class MessagesOfUserAdapter extends FirestoreRecyclerAdapter<ChatroomModel, MessagesOfUserAdapter.ChatroomModelViewHolder> {

     private final Context context;

    public MessagesOfUserAdapter(@NonNull FirestoreRecyclerOptions<ChatroomModel> options, Context context) {
        super(options);
        this.context = context;
    }

    @Override
    protected void onBindViewHolder(@NonNull ChatroomModelViewHolder holder, int position, @NonNull ChatroomModel model) {

        FirebaseUtil.getOtherUserFromChatroom(model.getUserIds())
                .get().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        userData otherUserModel = document.toObject(userData.class);

                        if (document != null && document.exists()) {
                            boolean lastMessageYouSend = model.getLastMessageSenderId().equals(FirebaseUtil.currentUserId());

                                if (otherUserModel.getProfileImageUrl() != null && !otherUserModel.getProfileImageUrl().isEmpty()) {
                                    Glide.with(context)
                                            .load(otherUserModel.getProfileImageUrl())
                                            .into(holder.profile_of_sender);
                                } else {
                                    Glide.with(context)
                                            .load(R.drawable.user)
                                            .into(holder.profile_of_sender);
                                }
                                holder.user_name.setText(otherUserModel.getName());

                                if (lastMessageYouSend) {
                                    holder.recent_chat_user.setText("You: " + model.getLastUserMessage());
                                } else {
                                    holder.recent_chat_user.setText(model.getLastUserMessage());
                                }
                                holder.time_of_chat.setText(FirebaseUtil.timestampToString(model.getLastMessageTimestamp()));

                                holder.itemView.setOnClickListener(v -> {
                                    Intent intent = new Intent(context, InboxAdmin.class);
                                    AndroidUtil.passUserModel(intent, otherUserModel);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    context.startActivity(intent);
                                });
                            }

                    }
                });

    }

    @NonNull
    @Override
    public ChatroomModelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.messages_admin_recycler, parent, false);
        return new ChatroomModelViewHolder(v);
    }

    class ChatroomModelViewHolder extends RecyclerView.ViewHolder {

        CircleImageView profile_of_sender;
        TextView user_name, recent_chat_user, time_of_chat;
        public ChatroomModelViewHolder(@NonNull View itemView) {
            super(itemView);

            profile_of_sender = itemView.findViewById(R.id.profile_of_sender);
            user_name = itemView.findViewById(R.id.user_name);
            recent_chat_user = itemView.findViewById(R.id.recent_chat_user);
            time_of_chat = itemView.findViewById(R.id.time_of_chats);


        }
    }
}
