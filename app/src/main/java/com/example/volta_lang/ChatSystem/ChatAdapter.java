package com.example.volta_lang.ChatSystem;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.volta_lang.R;
import com.example.volta_lang.Util.FirebaseUtil;
import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;

public class ChatAdapter extends FirestoreRecyclerAdapter<ChatMessageModel, ChatAdapter.ChatModelViewHolder> {

    private final Context context;

    public ChatAdapter(@NonNull FirestoreRecyclerOptions<ChatMessageModel> options, Context context) {
        super(options);
        this.context = context;
    }

    @Override
    protected void onBindViewHolder(@NonNull ChatModelViewHolder holder, int position, @NonNull ChatMessageModel model) {

        if (model.getSenderId().equals(FirebaseUtil.currentUserId())){
            holder.left_chat.setVisibility(View.GONE);
            holder.right_chat.setVisibility(View.VISIBLE);
            holder.right_chat_user.setText(model.getMessage());
        }else {
            holder.right_chat.setVisibility(View.GONE);
            holder.left_chat.setVisibility(View.VISIBLE);
            holder.left_chat_user.setText(model.getMessage());
        }
    }

    @NonNull
    @Override
    public ChatModelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.messages_design, parent, false);
        return new ChatModelViewHolder(v);
    }

    class ChatModelViewHolder extends RecyclerView.ViewHolder {
        LinearLayout left_chat, right_chat;
        TextView left_chat_user, right_chat_user;
        public ChatModelViewHolder(@NonNull View itemView) {
            super(itemView);

            left_chat = itemView.findViewById(R.id.left_layout);
            right_chat = itemView.findViewById(R.id.right_layout);
            left_chat_user = itemView.findViewById(R.id.left_chat_user);
            right_chat_user = itemView.findViewById(R.id.right_chat_user);
        }
    }
}
