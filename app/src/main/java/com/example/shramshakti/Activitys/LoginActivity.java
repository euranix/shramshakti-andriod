package com.example.shramshakti.Activitys;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.amazonaws.mobileconnectors.cognitoidentityprovider.CognitoDevice;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.CognitoUser;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.CognitoUserSession;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.continuations.AuthenticationContinuation;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.continuations.AuthenticationDetails;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.continuations.ChallengeContinuation;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.continuations.ForgotPasswordContinuation;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.continuations.MultiFactorAuthenticationContinuation;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.exceptions.CognitoIdentityProviderException;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.handlers.AuthenticationHandler;
import com.amazonaws.mobileconnectors.cognitoidentityprovider.handlers.ForgotPasswordHandler;
import com.example.shramshakti.R;
import com.example.shramshakti.Retrofit.RetrofitClient;
import com.example.shramshakti.constant.CognitoHelper;
import com.example.shramshakti.constant.JWTUtils;
import com.example.shramshakti.constant.PrefManager;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText, passwordEditText;
    private CognitoHelper cognitoHelper;
    public static CognitoUser user;
    PrefManager prefManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        cognitoHelper = new CognitoHelper(this);
        usernameEditText = findViewById(R.id.userName);
        passwordEditText = findViewById(R.id.password);
        prefManager = new PrefManager(this);
        findViewById(R.id.Login).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.startAnimation(AnimationUtils.loadAnimation(LoginActivity.this, R.anim.viewpush));
                if (TextUtils.isEmpty(usernameEditText.getText().toString()) || TextUtils.isEmpty(passwordEditText.getText().toString())){
                    Toast.makeText(LoginActivity.this, "Enter email or password", Toast.LENGTH_SHORT).show();
                } else {
                    //this code use for user login function
                    loginUser();
                }
            }
        });
        findViewById(R.id.forgetPassLyt).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onForgotPasswordClick(v);
            }
        });
    }

    private void loginUser() {
        ProgressDialog progressDialog=new ProgressDialog(this);
        progressDialog.setMessage("Loading..");
        progressDialog.show();

        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        user = cognitoHelper.getUserPool().getUser(username);
        user.signOut();
        AuthenticationHandler authenticationHandler = new AuthenticationHandler() {
            @Override
            public void onSuccess(CognitoUserSession userSession, CognitoDevice newDevice) {
                Log.d("Login", "Login successful: " + userSession.getIdToken().getJWTToken());
                progressDialog.dismiss();
                JSONObject jsonObject = JWTUtils.decodeJWT(userSession.getIdToken().getJWTToken());
                if (jsonObject != null) {
                    System.out.println("Decoded JSON: " + jsonObject.toString());
                    try {
                        JSONArray groupsArray = jsonObject.getJSONArray("cognito:groups");
                        String group = groupsArray.length() > 0 ? groupsArray.getString(0) : "No Group";
                        String exp = jsonObject.getString("exp");
                        String email = jsonObject.getString("email");


                            prefManager.setUserGroup(group);
                            prefManager.setUserExp(exp);
                            prefManager.setEmail(email);
                            prefManager.setlogin("true");


                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                        Toast.makeText(LoginActivity.this, "Login Successfully", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void getAuthenticationDetails(AuthenticationContinuation continuation, String userId) {
                AuthenticationDetails authenticationDetails = new AuthenticationDetails(userId, password, null);
                continuation.setAuthenticationDetails(authenticationDetails);
                continuation.continueTask();
            }

            @Override
            public void getMFACode(MultiFactorAuthenticationContinuation continuation) {
                // Handle MFA if required
            }

            @Override
            public void authenticationChallenge(ChallengeContinuation continuation) {
                // Handle custom challenges if any
            }

            @Override
            public void onFailure(Exception exception) {
                progressDialog.dismiss();
                Toast.makeText(LoginActivity.this, "Incorrect username or password.", Toast.LENGTH_SHORT).show();
                if (exception instanceof CognitoIdentityProviderException) {
                    Log.e("Login", "Login failed: " + exception.getMessage());
                } else {
                    Log.e("Login", "Unknown error: " + exception.getMessage());
                }
            }
        };
        user.getSessionInBackground(authenticationHandler);
    }

    public void onForgotPasswordClick(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reset Password");

        // Creating a container to set margins
        FrameLayout container = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,  // Width
                ViewGroup.LayoutParams.WRAP_CONTENT   // Height
        );
        params.setMargins(50, 0, 50, 0);  // Left, Top, Right, Bottom margin

        final EditText input = new EditText(this);
        input.setHint("Enter your username or email");
        input.setLayoutParams(params); // Applying margins

        container.addView(input);
        builder.setView(container);

        builder.setPositiveButton("Send Code", (dialog, which) -> {
            String username = input.getText().toString().trim();
            if (!username.isEmpty()) {
                sendResetCode(username);
            } else {
                Toast.makeText(LoginActivity.this, "Please enter a valid username", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }


    private void sendResetCode(String username) {
        CognitoUser user = cognitoHelper.getUserPool().getUser(username);
        user.forgotPasswordInBackground(new ForgotPasswordHandler() {
            @Override
            public void onSuccess() {
                Log.d("ForgotPassword", "Password reset successful");
                Toast.makeText(LoginActivity.this, "Password reset successful", Toast.LENGTH_LONG).show();
            }

            @Override
            public void getResetCode(ForgotPasswordContinuation continuation) {
                showVerificationDialog(continuation);
            }

            @Override
            public void onFailure(Exception exception) {
                Log.e("ForgotPassword", "Error: " + exception.getMessage());
                Toast.makeText(LoginActivity.this, "Error: " + exception.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showVerificationDialog(ForgotPasswordContinuation continuation) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Verification Code");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        final EditText codeInput = new EditText(this);
        codeInput.setHint("Enter Code");
        layout.addView(codeInput);

        final EditText newPasswordInput = new EditText(this);
        newPasswordInput.setHint("Enter New Password");
        newPasswordInput.setInputType(InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(newPasswordInput);

        builder.setView(layout);

        builder.setPositiveButton("Reset Password", (dialog, which) -> {
            String code = codeInput.getText().toString().trim();
            String newPassword = newPasswordInput.getText().toString().trim();

            if (!code.isEmpty() && !newPassword.isEmpty()) {
                continuation.setPassword(newPassword);
                continuation.setVerificationCode(code);
                continuation.continueTask();
            } else {
                Toast.makeText(LoginActivity.this, "Please enter valid details", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

}