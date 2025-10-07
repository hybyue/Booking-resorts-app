package com.example.volta_lang.BookingAdapterData;

import com.google.firebase.Timestamp;

public class BookOfUser {
    String currentDate;
    String dateSet;
    String name, username, userGmail, userToken;
    String  totalGuest, totalPrice, imageUrl, time;



    private String userUid;


    public BookOfUser(String currentDate, String dateSet, String name, String price, String totalGuest, String totalPrice, String imageUrl, String username, String time, String userGmail, String userToken) {
        this.currentDate = currentDate;
        this.dateSet = dateSet;
        this.name = name;
        this.totalGuest = totalGuest;
        this.totalPrice = totalPrice;
        this.imageUrl = imageUrl;
        this.username =  username;
        this.time = time;
        this.userGmail =userGmail;
        this.userToken = userToken;
    }

    public String getCurrentDate() {
        return currentDate;
    }

    public void setCurrentDate(String currentDate) {
        this.currentDate = currentDate;
    }

    public String getDateSet() {
        return dateSet;
    }

    public void setDateSet(String dateSet) {
        this.dateSet = dateSet;
    }



    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }



    public String getTotalGuest() {
        return totalGuest;
    }

    public void setTotalGuest(String totalGuest) {
        this.totalGuest = totalGuest;
    }

    public String getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(String totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }


    public String getUserUid() {
        return userUid;
    }

    public void setUserUid(String userUid) {
        this.userUid = userUid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserGmail() {
        return userGmail;
    }

    public void setUserGmail(String userGmail) {
        this.userGmail = userGmail;
    }

    public String getUserToken() {
        return userToken;
    }

    public void setUserToken(String userToken) {
        this.userToken = userToken;
    }

    public BookOfUser(){

    }
}
