package com.example.shramshakti.Activitys;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.amazonaws.mobileconnectors.cognitoidentityprovider.CognitoUser;
import com.dantsu.escposprinter.connection.DeviceConnection;
import com.dantsu.escposprinter.connection.bluetooth.BluetoothConnection;
import com.example.shramshakti.R;
import com.example.shramshakti.Retrofit.RetrofitClient;
import com.example.shramshakti.async.AsyncBluetoothEscPosPrint;
import com.example.shramshakti.async.AsyncEscPosPrint;
import com.example.shramshakti.async.AsyncEscPosPrinter;
import com.example.shramshakti.constant.CognitoHelper;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FinalActivity extends AppCompatActivity {

    private BluetoothConnection selectedDevice,selectedDevice1;
    public TextView Receipt_live, date_time_live, Member_Name_live,LSO_name_live,mobileNo , Amount_live, Center_live, CollectionType;
    private String receipt, Date_Time, LSO_Name, Member_Name, MemberAmount , memberMobile, collectionType;
    private Button print_user, printlso;
    private boolean isPrint = false;

    private int printFirst = 1;
    private CognitoUser user;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_final);

        print_user = findViewById(R.id.print_lyt1);
        printlso = findViewById(R.id.print_lyt2);
        Receipt_live = findViewById(R.id.Receipt_live);
        date_time_live = findViewById(R.id.date_time_live);
        Member_Name_live = findViewById(R.id.Member_Name_live);
        mobileNo = findViewById(R.id.mobile_no_live);
        LSO_name_live = findViewById(R.id.LSO_name_live);
        Amount_live = findViewById(R.id.Amount_live);
        Center_live=findViewById(R.id.Center_live);
        CollectionType=findViewById(R.id.CollectionType);

        // Initialize Cognito Helper
        CognitoHelper cognitoHelper = new CognitoHelper(this);
        user = cognitoHelper.getUserPool().getCurrentUser();

        //this code is used for getting the data from main activity
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            receipt = extras.getString("id_user");
            Date_Time = extras.getString("date_time");
            Member_Name = extras.getString("member_name");
            LSO_Name = extras.getString("los_name");
            memberMobile = extras.getString("memberMobile");
            MemberAmount = extras.getString("memberAmount");
            collectionType = extras.getString("collectionType");
        }

        date_time_live.setText(Date_Time);
        Receipt_live.setText(String.format("Receipt No: %s", receipt));
        LSO_name_live.setText(String.format("Field Officer Email: %s", LSO_Name));
        Member_Name_live.setText(Member_Name);
        mobileNo.setText(memberMobile);
        CollectionType.setText(collectionType);
        Center_live.setText("Shramshakti Pathsanstha, lchalkarniji");
        try {
            double amount = Double.parseDouble(MemberAmount);
            Amount_live.setText(String.format("₹%.2f", amount));
        } catch (NumberFormatException e) {
            Amount_live.setText("Invalid Amount"); // Handle error gracefully
        }

        print_user.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.startAnimation(AnimationUtils.loadAnimation(FinalActivity.this, R.anim.viewpush));
                printFirst = 1;
                isPrint = true;
                //this function is used for print the data.
                printBluetooth1();
            }
        });
        //this button is hide for print for lso
        printlso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.startAnimation(AnimationUtils.loadAnimation(FinalActivity.this, R.anim.viewpush));
                if (isPrint){
                    printFirst = 2;
                    printBluetooth1();
                } else {
                    Toast.makeText(FinalActivity.this, "Print User Receipt First", Toast.LENGTH_SHORT).show();
                }
            }
        });
        findViewById(R.id.logout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logOut();
            }
        });
    }

    public void printBluetooth() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH}, MainActivity.PERMISSION_BLUETOOTH);
        } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_ADMIN}, MainActivity.PERMISSION_BLUETOOTH_ADMIN);
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, MainActivity.PERMISSION_BLUETOOTH_CONNECT);
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_SCAN}, MainActivity.PERMISSION_BLUETOOTH_SCAN);
        } else {
            new AsyncBluetoothEscPosPrint(
                    this,
                    new AsyncEscPosPrint.OnPrintFinished() {
                        @Override
                        public void onError(AsyncEscPosPrinter asyncEscPosPrinter, int codeException) {
                            Log.e("Async.OnPrintFinished", "AsyncEscPosPrint.OnPrintFinished : An error occurred !");
                        }

                        @Override
                        public void onSuccess(AsyncEscPosPrinter asyncEscPosPrinter) {
                            switch (printFirst){
                                case 1:
                                    print_user.setVisibility(View.GONE);
                                    break;
                                case 2:
                                    printlso.setVisibility(View.GONE);
                                    break;
                                default:
                                    break;
                            }
                            Update_Print(receipt);
                            Log.i("Async.OnPrintFinished", "AsyncEscPosPrint.OnPrintFinished : Print is finished !");
                        }
                    }
            )
                    .execute(this.getAsyncEscPosPrinter1(selectedDevice));
        }
    }
    public void printBluetooth1() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH}, MainActivity.PERMISSION_BLUETOOTH);
        } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_ADMIN}, MainActivity.PERMISSION_BLUETOOTH_ADMIN);
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, MainActivity.PERMISSION_BLUETOOTH_CONNECT);
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_SCAN}, MainActivity.PERMISSION_BLUETOOTH_SCAN);
        } else {
            new AsyncBluetoothEscPosPrint(
                    this,
                    new AsyncEscPosPrint.OnPrintFinished() {
                        @Override
                        public void onError(AsyncEscPosPrinter asyncEscPosPrinter, int codeException) {
                            Log.e("Async.OnPrintFinished", "AsyncEscPosPrint.OnPrintFinished : An error occurred !");
                        }

                        @Override
                        public void onSuccess(AsyncEscPosPrinter asyncEscPosPrinter) {
                            switch (printFirst){
                                case 1:
                                    print_user.setVisibility(View.GONE);
                                    break;
                                case 2:
                                    printlso.setVisibility(View.GONE);
                                    startActivity(new Intent(FinalActivity.this, MainActivity.class));
                                    finish();
                                    break;
                                default:
                                    break;
                            }
                            Log.i("Async.OnPrintFinished", "AsyncEscPosPrint.OnPrintFinished : Print is finished !");
                        }
                    }
            )
                    .execute(this.getAsyncEscPosPrinter1(selectedDevice1));
        }
    }

    @SuppressLint("SimpleDateFormat")
    public AsyncEscPosPrinter getAsyncEscPosPrinter1(DeviceConnection printerConnection) {
        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
        AsyncEscPosPrinter printer = new AsyncEscPosPrinter(printerConnection, 203, 48f, 32);
        return printer.addTextToPrint(
                "[C]<b>--- Payment Receipt ---</b>\n" +
                        "[L]<b>Name</b>: " + Member_Name + "\n" +
                        "[L]<b>Mobile</b>: " + memberMobile + "\n" +
                        "[L]<b>Amount</b>: Rs." + MemberAmount + ".00/-\n" +
                        "[L]<b>Receipt Type</b>:" + collectionType + "\n" +
                        "[L]<b>Date</b>: "+ format.format(new Date()) + "\n" +
                        "[L]<b>Receipt No.</b>: "+ receipt + "\n" +
                        "[L]<b>FO</b>: " + LSO_Name + "\n" +
                        "[C]"+"<b>SHRAMSHAKTI PATHSANSTHA</b>"+"\n" +
                        "[C]<b>ICHALKARNJI</b>"
        );


//        return printer.addTextToPrint(
//                        "[C]-----------!! Payment Receipt !!-----------\n" +
//                        "[L]<b>Member Name</b>    :" +
//                        "[L]"+Member_Name +"\n" +
//                                "[L]<b>Mobile No.</b>     :" +
//                                "[L]"+memberMobile +"\n" +
//                                "[L]<b>LSO Name</b>       :" +
//                                "[L]"+LSO_Name +"\n" +
//                                "[L]<b>Amount</b>         :" +
//                                "[L]"+MemberAmount+".00\n" +
//                                "[L]<b>Date & Time</b>    :" +
//                                "[L]"+format.format(new Date())+"\n" +
//                                "[L]<b>Receipt No.</b>    :" +
//                                "[L]"+receipt+"\n" +
//                                "[L]<b>Center</b>         :" +
//                                "[L]"+center+"\n" +
//                                "[C]--------!! Thank You Shram Shakti !!--------");
    }

    @SuppressLint("SimpleDateFormat")
    public AsyncEscPosPrinter getAsyncEscPosPrinter(DeviceConnection printerConnection) {
        SimpleDateFormat format = new SimpleDateFormat("'on' yyyy-MM-dd 'at' HH:mm:ss");
        AsyncEscPosPrinter printer = new AsyncEscPosPrinter(printerConnection, 203, 48f, 32);
        return printer.addTextToPrint(
                "[C]-----------!! Payment Receipt !!-----------\n" +
                        "[L]<b>Member Name</b>    :" +
                        "[L]"+Member_Name +"\n" +
                        "[L]<b>Mobile No.</b>     :" +
                        "[L]"+memberMobile +"\n" +
                        "[L]<b>Field Officer Email</b>       :" +
                        "[L]"+LSO_Name +"\n" +
                        "[L]<b>Amount</b>         :" +
                        "[L]"+MemberAmount+".00\n" +
                        "[L]<b>Date & Time</b>    :" +
                        "[L]"+format.format(new Date())+"\n" +
                        "[L]<b>Receipt No.</b>    :" +
                        "[L]"+receipt+"\n" +
                        "[L]<b>Center</b>         :" +
                        "[L]"+"Shramshakti Pathsanstha, lchalkarniji"+"\n" +
                        "[C]--------!! Thank You Shram Shakti !!--------");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            switch (requestCode) {
                case MainActivity.PERMISSION_BLUETOOTH:
                case MainActivity.PERMISSION_BLUETOOTH_ADMIN:
                case MainActivity.PERMISSION_BLUETOOTH_CONNECT:
                case MainActivity.PERMISSION_BLUETOOTH_SCAN:
                    this.printBluetooth();
                    break;
            }
        }
    }

    private void Update_Print(String receipt) {
        ProgressDialog progressDialog=new ProgressDialog(this);
        progressDialog.setMessage("Loading..");
        progressDialog.show();
        Call<Object> call = RetrofitClient.getApi().Update_Print_Status(receipt);
        call.enqueue(new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                Log.i("20166","onResponse" + response);
                progressDialog.dismiss();
                try {
                    JSONObject jsonObject = new JSONObject(new Gson().toJson(response.body()));
                    String status = jsonObject.getString("status");
                    String massage = jsonObject.getString("message");
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                Log.i("20166","onFailure " + t);
                progressDialog.dismiss();
            }
        });
    }

    public void exitDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);
        builder.setTitle("BACK");
        builder.setMessage("are you sure you want to back?");
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                //Do nothing but close the dialog
                startActivity(new Intent(FinalActivity.this, MainActivity.class));
                finish();
                dialog.dismiss();
            }
        });
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Do nothing
                dialog.dismiss();
            }
        });
        AlertDialog alert = builder.create();
        alert.show();
    }

    public void logOut(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);
        builder.setTitle("Confirm");
        builder.setMessage("are you sure you want to logout?");
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                //Do nothing but close the dialog
                logoutUser();
                finish();
                dialog.dismiss();
            }
        });
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Do nothing
                dialog.dismiss();
            }
        });
        AlertDialog alert = builder.create();
        alert.show();
    }

    private void logoutUser() {
        if (user != null) {
            user.signOut(); // Logout from Cognito
        }

        // Clear user session data
        SplashActivity.prefManager.setUserGroup("");
        SplashActivity.prefManager.setUserExp("");
        SplashActivity.prefManager.setEmail("");
        SplashActivity.prefManager.setlogin("false");

        SplashActivity.prefManager.setclear();

        // Redirect to LoginActivity
        Intent intent = new Intent(FinalActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear back stack
        startActivity(intent);
        // Close MainActivity
        finishAffinity();
    }

    @Override
    public void onBackPressed() {
//        super.onBackPressed();
        exitDialog();
    }
}