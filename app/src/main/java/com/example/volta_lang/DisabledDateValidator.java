package com.example.volta_lang;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.android.material.datepicker.CalendarConstraints;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DisabledDateValidator implements CalendarConstraints.DateValidator, Parcelable {

    private List<String> disabledDates;

    public DisabledDateValidator(List<String> disabledDates) {
        this.disabledDates = disabledDates;
    }

    @Override
    public boolean isValid(long date) {
        // Convert the long date to a string in "MMMM d, yyyy" format
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy", Locale.US);
        String dateString = sdf.format(new Date(date));

        // Check if the date is disabled
        return !disabledDates.contains(dateString);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        // Write any data to the Parcel if needed
    }

    // Creator required for Parcelable
    public static final Parcelable.Creator<DisabledDateValidator> CREATOR = new Parcelable.Creator<DisabledDateValidator>() {
        @Override
        public DisabledDateValidator createFromParcel(Parcel in) {
            return new DisabledDateValidator(in);
        }

        @Override
        public DisabledDateValidator[] newArray(int size) {
            return new DisabledDateValidator[size];
        }
    };

    // Constructor for Parcelable
    private DisabledDateValidator(Parcel in) {
        // Read any data from the Parcel if needed
    }
}
