package com.example.shramshakti.Activitys;

import static com.example.easywaylocation.EasyWayLocation.LOCATION_SETTING_REQUEST_CODE;

import android.Manifest;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.amazonaws.mobileconnectors.cognitoidentityprovider.CognitoUser;
import com.example.easywaylocation.EasyWayLocation;
import com.example.easywaylocation.Listener;
import com.example.shramshakti.ModelResponse.ResultRequest;
import com.example.shramshakti.ModelResponse.UserInfo;
import com.example.shramshakti.R;
import com.example.shramshakti.Retrofit.RetrofitClient;
import com.example.shramshakti.constant.CognitoHelper;
import com.example.shramshakti.constant.PrefManager;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements Listener {

    private EditText mobile, amount;
//    private String memberName;
    public static final int PERMISSION_BLUETOOTH = 1;
    private final Locale locale = new Locale("id", "ID");
    private final DateFormat df = new SimpleDateFormat("dd-MMM-yyyy hh:mm:ss a", locale);
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(locale);
    private Button Pair;

    private boolean type=true;
    public static final int PERMISSION_BLUETOOTH_ADMIN = 2;
    public static final int PERMISSION_BLUETOOTH_CONNECT = 3;
    public static final int PERMISSION_BLUETOOTH_SCAN = 4;
    private Spinner product_type_spinner, expense_and_fee_spinner_type;
    private Spinner select_type_spinner;
    private TextView productType, expenseAndFee, selectType;
    private AutoCompleteTextView autoCompleteTextView;
    String status, massage;
    ArrayList<ResultRequest> personsList;
    ArrayList<UserInfo> userDetails;
    List<String> mStrings;
    String my_var;
    String id_user, member_id, rd_account, fd_acccount, pygmy_account, lat_lon;
    String loan_account_number, member_saving_accno, member_name, receipt_number, member_mobile_number, collection_amount, payment_mode;
    String receipt, datetime, memberName1, memberMobileNumber, collectionAmount, collectionType;
    EasyWayLocation easyWayLocation;
    private String add;
    ArrayAdapter<String> arrayAdapter;
    private String selectedCollectionType;
    private CognitoUser user;
    private CognitoHelper cognitoHelper;
    String[] productsTypes, typeOptions;
    PrefManager prefManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        autoCompleteTextView = findViewById(R.id.searchMember);
        mobile = findViewById(R.id.mobile_no);
        amount = findViewById(R.id.amount);
        Pair = findViewById(R.id.btnPiarUnpair);
        prefManager = new PrefManager(this);
        selectType = findViewById(R.id.selectType);
        select_type_spinner = findViewById(R.id.select_type_spinner);
        product_type_spinner = findViewById(R.id.product_type_spinner);
        productType = findViewById(R.id.productType);
        expense_and_fee_spinner_type = findViewById(R.id.expense_and_fee_spinner);
        expenseAndFee = findViewById(R.id.expenseAndFee);

        if (ActivityCompat.checkSelfPermission(MainActivity.this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            easyWayLocation = new EasyWayLocation(MainActivity.this, false,false,MainActivity.this);
        } else {
            ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 44);
        }

        // Initialize Cognito Helper
        cognitoHelper = new CognitoHelper(this);
        user = cognitoHelper.getUserPool().getCurrentUser(); // Get the current logged-in user

        long currentTime = System.currentTimeMillis() / 1000; // Convert to seconds
        try {
            long expirationTime = Long.parseLong(prefManager.getUserExp());
            if (expirationTime < currentTime) {
                logoutUser();
            }
            else
            {
                get_members_Data();

                if (SplashActivity.prefManager != null &&
                        ("admin".equalsIgnoreCase(SplashActivity.prefManager.getUserGroup())
                                || "data_entery_oprater".equalsIgnoreCase(SplashActivity.prefManager.getUserGroup()))) {
                    typeOptions = new String[]{"Products", "Expense Or Fee"};
                    productsTypes = new String[]{"Select Product Type","Loan", "Saving", "FD", "RD", "PYGMY", "Shares"};
                } else if (SplashActivity.prefManager != null && "field_officer".equalsIgnoreCase(SplashActivity.prefManager.getUserGroup())) {
                    // Data for Collection Type Spinner
                    typeOptions = new String[]{"Products"};
                    productsTypes = new String[]{"Loan", "Saving", "FD", "RD", "PYGMY"};
                }

                setUpSelectTypeSpinner();
                setupSpinners();
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
            logoutUser();
        }

        Log.e("time",prefManager.getUserExp());
        //this function is used for getting members data  and put into search bar


        autoCompleteTextView.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if(!b) {
                    // on focus off
                    String str = autoCompleteTextView.getText().toString();
                    ListAdapter listAdapter = autoCompleteTextView.getAdapter();
                    for(int i = 0; i < listAdapter.getCount(); i++) {
                        String temp = listAdapter.getItem(i).toString();
                        if(str.compareTo(temp) == 0) {
                            return;
                        }
                    }
                    autoCompleteTextView.setText("");
                }
            }
        });

        autoCompleteTextView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) { }

            @Override
            public void onTextChanged(CharSequence charSequence, int i3, int i1, int i2) {
                my_var=null;
            }

            @Override
            public void afterTextChanged(Editable editable) {
                //String str = autoCompleteTextView.getText().toString();
            }
        });
        autoCompleteTextView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                my_var = arrayAdapter.getItem(position).toString();
            }
        });

        personsList = new ArrayList<ResultRequest>();
        userDetails = new ArrayList<UserInfo>();
        mStrings = new ArrayList<String>();

        mobile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if(!b) {
                    // on focus off
                    String str = autoCompleteTextView.getText().toString();
                    ListAdapter listAdapter = autoCompleteTextView.getAdapter();
                    for(int i = 0; i < listAdapter.getCount(); i++) {
                        String temp = listAdapter.getItem(i).toString();
                        if(str.compareTo(temp) == 0) {
                            return;
                    }
                    }
                    autoCompleteTextView.setText("");
                }
            }
        });
        amount.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if(!b) {
                    // on focus off
                    String str = autoCompleteTextView.getText().toString();
                    ListAdapter listAdapter = autoCompleteTextView.getAdapter();
                    for(int i = 0; i < listAdapter.getCount(); i++) {
                        String temp = listAdapter.getItem(i).toString();
                        if(str.compareTo(temp) == 0) {
                            return;
                        }
                    }
                    autoCompleteTextView.setText("");
                }
            }
        });

        autoCompleteTextView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = (String) parent.getItemAtPosition(position);
                my_var = arrayAdapter.getItem(position).toString();
                for(ResultRequest userInfo: personsList) {
                    if(userInfo.getMember_name().equalsIgnoreCase(selectedItem)) {
                        id_user = userInfo.getId().toString();
                        member_id = userInfo.getMember_id().toString();
                        rd_account = userInfo.getRd_account().toString();
                        fd_acccount = userInfo.getFd_acccount().toString();
                        pygmy_account = userInfo.getPygmy_account().toString();
                        loan_account_number = userInfo.getLoan_account_number().toString();
                        member_saving_accno = userInfo.getMember_saving_accno().toString();
                        member_name = userInfo.getMember_name().toString();
                    }
                }
                Log.i("2015202", " id " + id_user);
            }
        });
        findViewById(R.id.submit_lyt).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.startAnimation(AnimationUtils.loadAnimation(MainActivity.this, R.anim.viewpush));
                if (TextUtils.isEmpty(autoCompleteTextView.getText().toString()) || TextUtils.isEmpty(mobile.getText().toString()) || TextUtils.isEmpty(amount.getText().toString())) {
                    Toast.makeText(MainActivity.this, "Please enter all details", Toast.LENGTH_SHORT).show();
                } else if (mobile.getText().toString().isEmpty()) {
                    mobile.setError("Enter Mobile");
                } else if(my_var==null) {
                    Toast.makeText(MainActivity.this, "Please select member name from drop down", Toast.LENGTH_SHORT).show();
                } else if (amount.getText().toString().isEmpty()) {
                    amount.setError("Enter Amount");
                } else if (Integer.parseInt(amount.getText().toString()) >0) {
                    if (ActivityCompat.checkSelfPermission(MainActivity.this,
                            Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        easyWayLocation = new EasyWayLocation(MainActivity.this, false, false, MainActivity.this);
                    } else {
                        ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 44);
                    }

                    SimpleDateFormat s = new SimpleDateFormat("MMyy");
                    String format = s.format(new Date());
                    Long tsLong = System.currentTimeMillis() / 1000;
                    String ts = tsLong.toString();
                    receipt_number = format + "S" + ts;
//                    memberName = autoCompleteTextView.getText().toString();
                    member_mobile_number = mobile.getText().toString();
                    collection_amount = amount.getText().toString();

                    if(isLocationEnabled(MainActivity.this)) {
                        if(isValidMobile(member_mobile_number)) {
                            if(selectedCollectionType.equalsIgnoreCase("Select Product Type")||selectedCollectionType.equalsIgnoreCase("Select Expense Type"))
                            {
                                Toast.makeText(MainActivity.this,"Select Type Of Payment",Toast.LENGTH_SHORT).show();
                            }
                            {
                                //this function is used for register the data in transaction table
                                  dataTransaction();
                               // Log.d("Log ", SplashActivity.prefManager.getUser_email() + "-" + member_name + "-" + member_id + "-" + collection_amount + "-" + payment_mode + "-" + receipt_number + "-" + member_mobile_number + "-" + add + "-" + lat_lon + "-" + selectedCollectionType);
                            }
                            } else {
                            mobile.setError("Enter Valid Number");
                        }
                    } else {
                        Toast.makeText(MainActivity.this,"Kindly On Your Location",Toast.LENGTH_SHORT).show();
                    }
                    // dataTransaction();
                } else {
                    amount.setError("Enter Valid Amount");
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

    private void setUpSelectTypeSpinner () {
        Spinner selectTypeSpinner = findViewById(R.id.select_type_spinner);
        ArrayAdapter<String> selectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, typeOptions);
        selectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        selectTypeSpinner.setAdapter(selectAdapter);
        selectTypeSpinner.setSelection(0);
        selectTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                String selectType = parentView.getItemAtPosition(position).toString();
                switch (selectType) {
                    case "Products":
                        expense_and_fee_spinner_type.setVisibility(View.GONE);
                        expenseAndFee.setVisibility(View.GONE);
                        product_type_spinner.setVisibility(View.VISIBLE);
                        productType.setVisibility(View.VISIBLE);
                        type=false;
                        break;
                    case "Expense Or Fee":
                        expense_and_fee_spinner_type.setVisibility(View.VISIBLE);
                        expenseAndFee.setVisibility(View.VISIBLE);
                        product_type_spinner.setVisibility(View.GONE);
                        productType.setVisibility(View.GONE);
                        type=true;
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
//                String selectType = "cash";
            }
        });
    }


    private void setupSpinners() {
        Spinner productTypeSpinner = findViewById(R.id.product_type_spinner);
        Spinner expenseAndFeeSpinner = findViewById(R.id.expense_and_fee_spinner);
        Spinner paymentTypeSpinner = findViewById(R.id.payment_type_spinner);

        // Data for Product Type Spinner
        String[] expenseAndFeeType = {"Select Expense Type","Traveling Expense", "Late Penalty", "Building Donation", "Entrance Fee", "Form Fee",
                "Stationary Charges", "Processing Fee", "Foundation Fee"};
        String[] paymentOptions = {"Cash", "KDCC Bank", "Bank Of Maharashtra", "Other"};

        // Adapter for Collection Type Spinner
        ArrayAdapter<String> productAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, productsTypes);
        productAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        productTypeSpinner.setAdapter(productAdapter);

        // Adapter for Product Type Spinner
        ArrayAdapter<String> expenseAndFeeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, expenseAndFeeType);
        expenseAndFeeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        expenseAndFeeSpinner.setAdapter(expenseAndFeeAdapter);

        // Adapter for Payment Type Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, paymentOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        paymentTypeSpinner.setAdapter(adapter);

//        // Set default selection to the first item (placeholder)
//        productTypeSpinner.setSelection(0);
//        expenseAndFeeSpinner.setSelection(0);

        // Handle Collection Type Selection
        productTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                if (position != 0) { // Ignore the placeholder
                    selectedCollectionType = productsTypes[position];
//                    Toast.makeText(MainActivity.this, "Selected: " + selectedCollectionType, Toast.LENGTH_SHORT).show();
//                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedCollectionType = "null";
            }
        });

        // Handle Product Type Selection
        expenseAndFeeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                if (position != 0) { // Ignore the placeholder
                    selectedCollectionType = expenseAndFeeType[position]; // Override previous value
//                    Toast.makeText(MainActivity.this, "Selected: " + selectedCollectionType, Toast.LENGTH_SHORT).show();
//                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedCollectionType = "null";
            }
        });
        paymentTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                payment_mode = parentView.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                payment_mode = "cash";
            }
        });
    }

    private boolean check_auto(String str) {
        boolean check=false;
        ListAdapter listAdapter = autoCompleteTextView.getAdapter();
        for(int i = 0; i < listAdapter.getCount(); i++) {
            String temp = listAdapter.getItem(i).toString();
            if(str.compareTo(temp) == 0) {
                check=false;
            } else {
                check=true;
            }
        }
        return check;
        //autoCompleteTextView.setText("");
    }

    public static boolean isValidMobile(String phone) {
        boolean check=false;
        if (phone.length() > 9 && phone.length() < 11) {
            if (!phone.equalsIgnoreCase("111111111")) {
                if (!phone.equalsIgnoreCase("2222222222")) {
                    if (!phone.equalsIgnoreCase("3333333333")) {
                        if (!phone.equalsIgnoreCase("4444444444")) {
                            if (!phone.equalsIgnoreCase("5555555555")) {
                                if (!phone.equalsIgnoreCase("666666666")) {
                                    if (!phone.equalsIgnoreCase("7777777777")) {
                                        if (!phone.equalsIgnoreCase("8888888888")) {
                                            if (!phone.equalsIgnoreCase("9999999999")) {
                                                if (!phone.equalsIgnoreCase("0000000000")) {
                                                    if (!phone.equalsIgnoreCase("1234567891")) {
                                                        check=true;
                                                    } else {
                                                        check= false;
                                                    }
                                                } else {
                                                    check= false;
                                                }
                                            } else {
                                                check= false;
                                            }
                                        } else {
                                            check= false;
                                        }
                                    } else {
                                        check= false;
                                    }
                                } else {
                                    check= false;
                                }
                            } else {
                                check= false;
                            }
                        } else {
                            check= false;
                        }
                    } else {
                        check= false;
                    }

                } else {
                    check= false;
                }
            } else {
                check= false;
            }

        } else {
            check= false;
        }
        return check;
    }

    @Override
    public void locationOn() {
        Toast.makeText(this, "Location ON", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void currentLocation(Location location) {
        add = getCompleteAddressString(location.getLatitude(),location.getLongitude());
        lat_lon = String.valueOf(location.getLatitude()+","+location.getLongitude());
    }

    @Override
    public void locationCancelled() {
        Toast.makeText(this, "Location Cancelled", Toast.LENGTH_SHORT).show();
    }
    private String getCompleteAddressString(double LATITUDE, double LONGITUDE) {
        String strAdd = "";
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(LATITUDE, LONGITUDE, 1);
            if (addresses != null) {
                Address returnedAddress = addresses.get(0);
                StringBuilder strReturnedAddress = new StringBuilder("");
                for (int i = 0; i <= returnedAddress.getMaxAddressLineIndex(); i++) {
                    strReturnedAddress.append(returnedAddress.getAddressLine(i)).append("\n");
                }
                strAdd = strReturnedAddress.toString();

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return strAdd;
    }

    @Override
    protected void onResume() {
        super.onResume();
        easyWayLocation.startLocation();
    }

    @Override
    protected void onPause() {
        super.onPause();
        easyWayLocation.endUpdates();
    }

    public static Boolean isLocationEnabled(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // This is a new method provided in API 28
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            return lm.isLocationEnabled();
        } else {
            // This was deprecated in API 28
            int mode = Settings.Secure.getInt(context.getContentResolver(), Settings.Secure.LOCATION_MODE,
                    Settings.Secure.LOCATION_MODE_OFF);
            return (mode != Settings.Secure.LOCATION_MODE_OFF);
        }
    }

    private void dataTransaction() {
        ProgressDialog progressDialog=new ProgressDialog(this);
        progressDialog.setMessage("Loading..");
        progressDialog.show();
        Call<Object> call = RetrofitClient.getApi().addTransaction(SplashActivity.prefManager.getUser_email(), member_name, member_id, collection_amount,
                payment_mode, receipt_number, member_mobile_number, add, lat_lon, selectedCollectionType);
        call.enqueue(new Callback<Object>() {
            @Override
            public void onResponse(@NonNull Call<Object> call, @NonNull Response<Object> response) {
                progressDialog.dismiss();
                Log.i("2015","onResponse mm"+ response);
                try {
                    JSONObject jsonObject  = new JSONObject(new Gson().toJson(response.body()));
                    status = jsonObject.getString("status");
                    massage = jsonObject.getString("message");
                    JSONArray jsonArray = jsonObject.getJSONArray("data");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject object = jsonArray.getJSONObject(i);
                        receipt = object.getString("receipt_number");
                        datetime = object.getString("date_time");
                        memberName1 = object.getString("member_name");
                        memberMobileNumber = object.getString("member_mobile_number");
                        collectionAmount = object.getString("collection_amount");
                        collectionType = object.getString("collection_type");
                    }

                    if(status.equals("1")){
                        //this code is used for go to final (print ) activity with the values
                        Intent intent = new Intent(MainActivity.this, FinalActivity.class);
                        intent.putExtra("id_user", receipt);
                        intent.putExtra("date_time", datetime);
                        intent.putExtra("center_name", pygmy_account);
                        intent.putExtra("member_name",memberName1);
                        intent.putExtra("los_name", SplashActivity.prefManager.getUser_email());
                        intent.putExtra("memberMobile", memberMobileNumber);
                        intent.putExtra("memberAmount", collectionAmount);
                        intent.putExtra("collectionType", collectionType);
                        startActivity(intent);
                        finish();
                        Toast.makeText(MainActivity.this, "Submit Successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "error", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                progressDialog.dismiss();
                Log.i("20166","oof " + t);
            }
        });
    }

    public void get_members_Data(){
        ProgressDialog progressDialog=new ProgressDialog(this);
        progressDialog.setMessage("Loading..");
        progressDialog.show();
        Call<Object> call = RetrofitClient.getApi().getUsers();
        call.enqueue(new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                progressDialog.dismiss();
                try {
                    JSONObject json = new JSONObject(new Gson().toJson(response.body()));
                    JSONArray jsonArray = json.getJSONArray("result");
                    ArrayList<String> member_Name = new ArrayList<>();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject object = jsonArray.getJSONObject(i);
                        ResultRequest name = new ResultRequest();
                        name.setId(object.getString("id"));
                        name.setMember_id(object.getString("member_id"));
                        if(object.has("rd_account")) {
                            name.setRd_account(object.getString("rd_account"));
                        }
                        else
                        {
                            name.setRd_account("");
                        }
                        if(object.has("fd_acccount")) {
                            name.setFd_acccount(object.getString("fd_acccount"));
                        }
                        else
                        {
                            name.setFd_acccount("");
                        }
                        if(object.has("pygmy_account")) {
                            name.setPygmy_account(object.getString("pygmy_account"));
                        }
                        else
                        {
                            name.setPygmy_account("");
                        }


                        name.setLoan_account_number(object.getString("loan_account_number"));
                        name.setMember_saving_accno(object.getString("member_saving_accno"));
                        name.setMember_name(object.getString("member_name"));
                        personsList.add(name);
                        member_Name.add(object.getString("member_name"));
                    }
                    arrayAdapter = new ArrayAdapter<String>(MainActivity.this, android.R.layout.simple_dropdown_item_1line, member_Name);
                    autoCompleteTextView.setAdapter(arrayAdapter);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                progressDialog.dismiss();
                Log.i("2016","onFailure  21 " + t);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case LOCATION_SETTING_REQUEST_CODE:
                easyWayLocation.onActivityResult(resultCode);
                break;
        }
    }

    public void logOut(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);
        builder.setTitle("Confirm");
        builder.setMessage("are you sure you want to logout?");
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                // Do nothing but close the dialog
                logoutUser();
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

        if (LoginActivity.user != null) {
            LoginActivity.user.signOut(); // Logout from Cognito
        }

        // Clear user session data
        prefManager.setUserGroup("");
        prefManager.setUserExp("");
        prefManager.setEmail("");
        prefManager.setlogin("false");

        prefManager.setclear();

        // Redirect to LoginActivity
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear back stack
        startActivity(intent);
        finishAffinity(); // Close MainActivity
        ///onDestroy();
    }

    @Override
    public void onBackPressed() {
//        super.onBackPressed();
        //super.onBackPressed();
      //  super.onBackPressed();
        exitDialog();
    }

    public void exitDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);
        builder.setTitle("EXIT");
        builder.setMessage("are you sure you want to exit?");
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                //Do nothing but close the dialog
                finishAffinity();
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
}
