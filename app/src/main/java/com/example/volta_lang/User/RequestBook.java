package com.example.volta_lang.User;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.volta_lang.Admin.userData;
import com.example.volta_lang.DisabledDateValidator;
import com.example.volta_lang.FcmNotificationsSender;
import com.example.volta_lang.R;
import com.example.volta_lang.Util.AndroidUtil;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class RequestBook extends AppCompatActivity {


    private Context context;
    Activity activity;

    private Calendar selectedStartDate;
    private ImageView url, backB;
    private TextView nameV, locationV, currentDating, totalNight, price, guestVieww, guestVieww2, guestVieww3, totalPrice, paymentSelect, paymentSet;
    private EditText editDate, howlong, howGuests;
    private Button requestB, addMessage;

    private FirebaseAuth fAuth;
    private FirebaseFirestore fStore;

    int parent_price;
    int totalGuest = 5;
    int totalChild = 0;
    int totalInfant = 0;

    ImageView img;
    ProgressBar progressBar;
    int defaultPrice;

    String selectedDate;
    String clientId = "AS3r6vGaQPyWQ6K-s5MGs_WYeCE6R_J_dduuAp2qAnykyRiX1nIYiYwz6ZDlKtLMWMEpxyrobxCLjZmu";
    ImageView gcash, paypal;

    int PAYPAL_REQUEST_CODE = 123;
    public static PayPalConfiguration configuration;

    int paymentPrice = 100;
    List<String> bookedDatesList = new ArrayList<>();

    userData otherUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_book);


        context = this;
        activity = this;



        String name = getIntent().getStringExtra("Venue");
        String location = getIntent().getStringExtra("Location");
        String image = getIntent().getStringExtra("Image");
        String priceV = getIntent().getStringExtra("Price");


        editDate = findViewById(R.id.editDate);
        howGuests = findViewById(R.id.how_many_guest);
        howlong = findViewById(R.id.how_long_day);
        totalNight = findViewById(R.id.totalNight);
        fAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();
        guestVieww = findViewById(R.id.gestsView);
        guestVieww2 = findViewById(R.id.gestsView2);
        guestVieww3 = findViewById(R.id.gestsView3);
        totalPrice = findViewById(R.id.totalPrice);
        img = findViewById(R.id.url);
        progressBar = findViewById(R.id.progressBar);
        backB = findViewById(R.id.backB);
        paymentSet = findViewById(R.id.paymentset);
        addMessage = findViewById(R.id.addMessage);

        addMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), InboxActivity.class));
            }
        });


        backB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        NumberFormat numberFormat = NumberFormat.getInstance();
        numberFormat.setGroupingUsed(true);


        if (totalGuest <= 5) {
            guestVieww.setText(totalGuest + " adults");
        } else if (totalChild <= 1) {
            guestVieww.setText(totalChild + " Child");
        } else if (totalInfant <= 1) {
            guestVieww.setText(totalInfant + " infant");
        }


        howGuests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showGuests();
            }
        });


        howlong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog();
            }
        });


        editDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDatePicker();
            }
        });

        totalNight.setText("7:30 AM");

        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, 2);
        String currentDates = DateFormat.getDateInstance(DateFormat.LONG).format(c.getTime());
        currentDating = findViewById(R.id.viewDate);

        currentDating.setText(currentDates);

        url = findViewById(R.id.url);
        nameV = findViewById(R.id.venueName1);
        locationV = findViewById(R.id.locate);

        price = findViewById(R.id.priceless);


        nameV.setText(name);
        locationV.setText(location);
        Glide.with(this)
                .load(image)
                .into(url);

        price.setText(priceV);


        defaultPrice = Integer.parseInt(price.getText().toString().replace(",", ""));
        parent_price = defaultPrice + 250;
        totalPrice.setText("Php " + numberFormat.format(parent_price));

        paymentSelect = findViewById(R.id.selectPayment);

        paymentSelect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectPaymentMethod();
            }
        });


        requestB = findViewById(R.id.requestBook);
        requestB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String selectedPaymentMethod = paymentSet.getText().toString().trim();

                if (!selectedPaymentMethod.equalsIgnoreCase("Gcash") && !selectedPaymentMethod.equalsIgnoreCase("Paypal")) {
                    Toast.makeText(RequestBook.this, "Please select a payment", Toast.LENGTH_SHORT).show();
                    return;
                }
                progressBar.setVisibility(View.VISIBLE);
                requestBooking();
            }
        });

    }


    private void requestBooking() {

        fStore.collection("BookOfUser")
                .whereEqualTo("userUid", fAuth.getCurrentUser().getUid())
                .limit(1)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();
                            if (querySnapshot != null && !querySnapshot.isEmpty()) {
                                progressBar.setVisibility(View.INVISIBLE);
                                Toast.makeText(RequestBook.this, "You already have an existing booking", Toast.LENGTH_SHORT).show();
                            } else {
                                checkAcceptedBookings();
                            }
                        } else {
                            Log.e("TAG", "Error checking existing booking: " + task.getException().getMessage());
                            Toast.makeText(RequestBook.this, "Error checking existing booking", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void checkAcceptedBookings() {
        fStore.collection("AcceptedBookings")
                .whereEqualTo("userUid", fAuth.getCurrentUser().getUid())
                .limit(1)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();
                            if (querySnapshot != null && !querySnapshot.isEmpty()) {
                                progressBar.setVisibility(View.INVISIBLE);
                                Toast.makeText(RequestBook.this, "You already have an accepted booking", Toast.LENGTH_SHORT).show();
                            } else {
                                performNewBooking();
                            }
                        } else {
                            Log.e("TAG", "Error checking accepted booking: " + task.getException().getMessage());
                            Toast.makeText(RequestBook.this, "Error checking accepted booking", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void performNewBooking() {
        String currentsDate;
        Calendar calendar = Calendar.getInstance();
        String guest = guestVieww.getText().toString().trim();


        SimpleDateFormat saveFormat = new SimpleDateFormat("MMMM dd, yyyy");
        currentsDate = saveFormat.format(calendar.getTime());

        final HashMap<String, Object> book = new HashMap<>();



        fStore.collection("users").document(fAuth.getCurrentUser().getUid())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            progressBar.setVisibility(View.INVISIBLE);
                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {
                                String username = document.getString("name");
                                String gmail = document.getString("email");
                                String userToken = document.getString("Token");
                                String imageUrl = getIntent().getStringExtra("Image");

                                book.put("userToken", userToken);
                                book.put("userUid", fAuth.getCurrentUser().getUid());
                                book.put("username", username);
                                book.put("userGmail", gmail);
                                book.put("name", nameV.getText().toString());
                                book.put("currentDate", currentsDate);
                                book.put("dateSet", currentDating.getText().toString());
                                book.put("time", totalNight.getText().toString());
                                book.put("totalGuest", guestVieww.getText().toString());
                                book.put("totalPrice", totalPrice.getText().toString());
                                book.put("imageUrl", imageUrl);
                                book.put("payment", paymentSet.getText().toString());


                                fStore.collection("BookOfUser")
                                        .add(book)
                                        .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                                            @Override
                                            public void onComplete(@NonNull Task<DocumentReference> task) {
                                                progressBar.setVisibility(View.INVISIBLE);
                                                String adminToken = "enBbI7UkSu-I1autLz9EUO:APA91bGbQCdLIiohwReyLFOkcVzPqq0Z8pVY_imkpsM8I4AACtfqaNaHBaY2pRQZ9tKkPUgIMNeqwR4H3YByYmESeHMOy_SDe7yCrIyT4faEwsBYXFWXQVoAKo_cozqhV6ufo0_6uh8d";
                                                sendNotifications(adminToken, "Book Venue", "New reserve of the venue check it out");
                                                Toast.makeText(RequestBook.this, "Book successful", Toast.LENGTH_SHORT).show();
                                                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                                                finish();
                                            }
                                        });
                            } else {
                                progressBar.setVisibility(View.INVISIBLE);
                                Toast.makeText(RequestBook.this, "User data not found", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            progressBar.setVisibility(View.INVISIBLE);
                            Log.e("TAG", "Error fetching user data: " + task.getException().getMessage());
                            Toast.makeText(RequestBook.this, "Error fetching user data", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void sendNotifications(String userToken, String title, String message) {
        FcmNotificationsSender fcmSender = new FcmNotificationsSender(userToken, title, message, context, activity);
        fcmSender.SendNotifications();
    }

    private void showGuests() {

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.how_many_guests);

        ImageView exit1 = dialog.findViewById(R.id.exit1);
        Button savePeople = dialog.findViewById(R.id.savePeople);
        EditText clearGuest = dialog.findViewById(R.id.clearGuest);

        Button addGuest = dialog.findViewById(R.id.addguest);
        Button minusGuest = dialog.findViewById(R.id.minusguest);
        EditText guest = dialog.findViewById(R.id.adultTotal);
        guest.setHighlightColor(Color.parseColor("#FFFFFF"));

        Button addChild = dialog.findViewById(R.id.addChild);
        Button minusChild = dialog.findViewById(R.id.minusChild);
        EditText child = dialog.findViewById(R.id.childTotal);


        Button addInfant = dialog.findViewById(R.id.addInfant);
        Button minusInfant = dialog.findViewById(R.id.minusInfant);
        EditText infant = dialog.findViewById(R.id.infantTotal);


        guest.setText(String.valueOf(totalGuest));
        child.setText(String.valueOf(totalChild));
        infant.setText(String.valueOf(totalInfant));


        guest.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                try {
                    totalGuest = Integer.parseInt(editable.toString());
                } catch (NumberFormatException e) {
                    totalGuest = 1;
                }
            }
        });

        addGuest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (totalGuest < 30) {
                    totalGuest++;
                } else {
                    Toast.makeText(getApplicationContext(), "Reach the maximum number", Toast.LENGTH_SHORT).show();
                }
                guest.setText(String.valueOf(totalGuest));
            }
        });

        minusGuest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (totalGuest > 5) {
                    totalGuest--;
                }
                guest.setText(String.valueOf(totalGuest));
            }
        });

        child.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                try {
                    totalChild = Integer.parseInt(editable.toString());
                } catch (NumberFormatException e) {
                    totalChild = 1; // or set it to a default value
                }
            }
        });

        addChild.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (totalChild < 20) {
                    totalChild++;
                } else {
                    Toast.makeText(getApplicationContext(), "Reach the maximum number", Toast.LENGTH_SHORT).show();
                }
                child.setText(String.valueOf(totalChild));
            }
        });

        minusChild.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (totalChild > 0) {
                    totalChild--;
                }
                child.setText(String.valueOf(totalChild));
            }
        });

        infant.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                try {
                    totalInfant = Integer.parseInt(editable.toString());
                } catch (NumberFormatException e) {
                    totalInfant = 1;
                }
            }
        });

        addInfant.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (totalInfant < 10) {
                    totalInfant++;
                } else {
                    Toast.makeText(getApplicationContext(), "Reach the maximum number", Toast.LENGTH_SHORT).show();
                }
                infant.setText(String.valueOf(totalInfant));
            }
        });

        minusInfant.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (totalInfant > 0) {
                    totalInfant--;
                }
                infant.setText(String.valueOf(totalInfant));
            }
        });


        exit1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        savePeople.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (totalGuest == 1) {
                    guestVieww.setText(totalGuest + " adult");
                } else if (totalGuest >= 2) {
                    guestVieww.setText(totalGuest + " adults");

                }

                if (totalChild == 1) {
                    guestVieww2.setText(", " + totalChild + " child");
                } else if (totalChild >= 2) {
                    guestVieww2.setText(", " + totalChild + " child's");

                }

                if (totalInfant == 1) {
                    guestVieww3.setText(", " + totalInfant + " infant");
                } else if (totalInfant >= 2) {
                    guestVieww3.setText(", " + totalInfant + " infants");

                }

                guest.setEnabled(false);
                child.setEnabled(false);
                infant.setEnabled(false);

                dialog.dismiss();


            }
        });


        clearGuest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                totalGuest = 1;
                totalChild = 0;
                totalInfant = 0;

                guest.setText(String.valueOf(totalGuest));
                child.setText(String.valueOf(totalChild));
                infant.setText(String.valueOf(totalInfant));

            }
        });


        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        dialog.getWindow().setGravity(Gravity.BOTTOM);

    }

    private void showDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.activity_time);


        ImageView exit = dialog.findViewById(R.id.exit1);
        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });


        RadioGroup radioGroup = dialog.findViewById(R.id.groupButton);
        // Set a listener for the radio group
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // Handle radio button selection changes if needed
            }
        });

        // Find the "Save" button
        Button saveButton = dialog.findViewById(R.id.saveMo);
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Check which radio button is selected
                int checkedRadioButtonId = radioGroup.getCheckedRadioButtonId();

                if (checkedRadioButtonId == R.id.morningSet) {
                    // User selected Morning
                    totalNight.setText("7:30 AM");
                } else if (checkedRadioButtonId == R.id.nightSet) {
                    // User selected Evening
                    totalNight.setText("7:30 PM");
                }


                // Dismiss the dialog after setting the text
                dialog.dismiss();
            }
        });

        EditText costum = dialog.findViewById(R.id.costum);
        costum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                timePicker();
            }
        });

        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        dialog.getWindow().setGravity(Gravity.BOTTOM);

    }

    private  void timePicker(){
        final Calendar calendar = Calendar.getInstance();
        int hourOfDay = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {

                        handleTimeSelection(hourOfDay, minute);
                    }
                },
                hourOfDay,
                minute,
                false);

        // Show the dialog
        timePickerDialog.show();
    }

    private void handleTimeSelection(int hourOfDay, int minute) {
        String amPm;
        if (hourOfDay >= 0 && hourOfDay < 12) {
            amPm = "AM";
            if (hourOfDay == 0) {
                hourOfDay = 12;
            }
        } else {
            amPm = "PM";

            if (hourOfDay > 12) {
                hourOfDay -= 12;
            }
            if (hourOfDay == 0) {
                hourOfDay = 12;
            }
        }

        String selectedTime = String.format(Locale.getDefault(), "%02d:%02d %s", hourOfDay, minute, amPm);
        totalNight.setText(selectedTime);
    }


    private void openDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int day) {
                selectedStartDate = Calendar.getInstance();
                selectedStartDate.set(year, month, day);


                SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy", Locale.US);
                String formattedDate = sdf.format(selectedStartDate.getTime());
                currentDating.setText(formattedDate);
            }
        }, 2023, 01, 20);

        Calendar currentDate = Calendar.getInstance();
        currentDate.add(Calendar.DAY_OF_MONTH, 2);
        datePickerDialog.getDatePicker().setMinDate(currentDate.getTimeInMillis());

        Calendar futureDate = Calendar.getInstance();
        futureDate.add(Calendar.MONTH, 9);
        datePickerDialog.getDatePicker().setMaxDate(futureDate.getTimeInMillis());

        datePickerDialog.show();
    }


//    private void openDatePicker() {
//        FirebaseFirestore.getInstance().collection("BookOfUser")
//                .get()
//                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
//                    @Override
//                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
//                        List<String> bookedDatesList = new ArrayList<>();
//
//                        // Iterate through all documents in the collection
//                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
//                            // Retrieve booked dates as a single string
//                            String documentBookedDates = document.getString("dateSet");
//
//                            // Split the string into a List<String> using comma as the delimiter
//                            if (documentBookedDates != null && !documentBookedDates.isEmpty()) {
//                                String[] dateArray = documentBookedDates.split(", ");
//                                Collections.addAll(bookedDatesList, dateArray);
//                            }
//                        }
//
//                        if (!bookedDatesList.isEmpty()) {
//                            CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder();
//
//                            // Set the start date to the current date
//                            Calendar currentDate = Calendar.getInstance();
//                            constraintsBuilder.setStart(currentDate.getTimeInMillis());
//
//                            // Set the end date to 5 months from the current date
//                            Calendar futureDate = Calendar.getInstance();
//                            futureDate.add(Calendar.MONTH, 5);
//                            constraintsBuilder.setEnd(futureDate.getTimeInMillis());
//
//                            CalendarConstraints.DateValidator dateValidator = new DisabledDateValidator(bookedDatesList);
//                            constraintsBuilder.setValidator(dateValidator);
//
//                            MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker();
//                            builder.setCalendarConstraints(constraintsBuilder.build());
//                            MaterialDatePicker<Long> materialDatePicker = builder.build();
//
//                            materialDatePicker.addOnPositiveButtonClickListener(new MaterialPickerOnPositiveButtonClickListener<Long>() {
//                                @Override
//                                public void onPositiveButtonClick(Long selection) {
//                                    // Convert the selected date to a string in "MMMM d, yyyy" format
//                                    SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy", Locale.US);
//                                    String selectedDate = sdf.format(new Date(selection));
//
//                                    // Update the currentDating TextView
//                                    currentDating.setText(selectedDate);
//                                }
//                            });
//
//                            materialDatePicker.show(getSupportFragmentManager(), materialDatePicker.toString());
//                        } else {
//                            Toast.makeText(RequestBook.this, "No booked dates found", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                })
//                .addOnFailureListener(new OnFailureListener() {
//                    @Override
//                    public void onFailure(@NonNull Exception e) {
//                        // Handle the failure case
//                        Log.e("TAG", "Error fetching booked dates: " + e.getMessage());
//                        Toast.makeText(RequestBook.this, "Error fetching booked dates", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
//



    private void selectPaymentMethod() {

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.payment_choose);

        ImageView exit = dialog.findViewById(R.id.exit1);
        gcash = dialog.findViewById(R.id.imageView10);
        paypal = dialog.findViewById(R.id.imageView12);


        configuration = new PayPalConfiguration().environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId(clientId);

        paypal.setOnClickListener(v -> {
            paymentSet.setText("Paypal");
            paymentSelect.setText("Paypal");
            dialog.dismiss();
        });
        gcash.setOnClickListener(v -> {
            paymentSet.setText("Gcash");
            paymentSelect.setText("Gcash");
            dialog.dismiss();
        });

        exit.setOnClickListener(v -> dialog.dismiss());


        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
        dialog.getWindow().setGravity(Gravity.BOTTOM);

    }

//    private void getPayment() {
//        String amount = String.valueOf(paymentPrice);
//
//        PayPalPayment payment = new PayPalPayment(new BigDecimal(
//                String.valueOf(amount)), "PHP", "Venue Vista", PayPalPayment.PAYMENT_INTENT_SALE);
//
//        Intent paid = new Intent(this, PaymentActivity.class);
//        paid.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, configuration);
//        paid.putExtra(PaymentActivity.EXTRA_PAYMENT, payment);
//
//        startActivityForResult(paid, PAYPAL_REQUEST_CODE);
//
//
//    }
//
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//
//        if(requestCode==PAYPAL_REQUEST_CODE){
//
//            PaymentConfirmation paymentConfirmation = data.getParcelableExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION);
//
//            if(paymentConfirmation != null){
//
//
//                try {
//                    String paymentDetails = paymentConfirmation.toJSONObject().toString();
//                    JSONObject object = new JSONObject(paymentDetails);
//
//
//
//
//                } catch (JSONException e) {
//                    Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
//                }
//            } else if (requestCode == Activity.RESULT_CANCELED) {
//
//                Toast.makeText(this, "Canceled payment", Toast.LENGTH_SHORT).show();
//
//            }
//
//        } else if (requestCode == PaymentActivity.RESULT_EXTRAS_INVALID) {
//            Toast.makeText(this, "Invalid Payment", Toast.LENGTH_SHORT).show();
//        }
//    }

}