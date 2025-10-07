package com.example.volta_lang.Util;

import android.content.Intent;

import com.example.volta_lang.Admin.userData;
import com.example.volta_lang.BookingAdapterData.BookOfUser;
import com.google.firebase.auth.FirebaseAuth;

public class AndroidUtil {


    public  static  void passUserModel(Intent intent, userData model){
        intent.putExtra("name", model.getName());
        intent.putExtra("profileImageUrl", model.getProfileImageUrl());
        intent.putExtra("userId", model.getUserId());
    }

    public static userData getUserDataOnIntent(Intent intent){
        userData userDatas = new userData();

        userDatas.setName(intent.getStringExtra("name"));
        userDatas.setProfileImageUrl(intent.getStringExtra("profileImageUrl"));
        userDatas.setUserId(intent.getStringExtra("userId"));
        return userDatas;
    }

}
