package com.example.shramshakti.Activitys;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.shramshakti.R;


public class Passcode_activity extends AppCompatActivity {

//    PasscodeView passcodeView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passcode_activity);
//        passcodeView = findViewById(R.id.passcodeview);
//
//        // to set length of password as here
//        // we have set the length as 5 digits
//        passcodeView.setPasscodeLength(5)
//                // to set pincode or passcode
//                .setLocalPasscode(SplashActivity.prefManager.getUser_Account())
//
//                // to set listener to it to check whether
//                // passwords has matched or failed
//                .setListener(new PasscodeView.PasscodeViewListener() {
//                    @RequiresApi(api = Build.VERSION_CODES.P)
//                    @Override
//                    public void onFail() {
//
//                        // to show message when Password is incorrect
//                        Toast.makeText(Passcode_activity.this, "Password is wrong!", Toast.LENGTH_SHORT).show();
//
//                    }
//
//                    @Override
//                    public void onSuccess(String number) {
//                        Intent intent_passcode = new Intent(Passcode_activity.this, MainActivity.class);
//                        startActivity(intent_passcode);
//                        finish();
//                    }
//                });
    }

}