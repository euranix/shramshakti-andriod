package com.example.shramshakti.constant;

import android.content.Context;

import com.amazonaws.mobileconnectors.cognitoidentityprovider.CognitoUserPool;
import com.amazonaws.regions.Regions;

public class CognitoHelper {
    private CognitoUserPool userPool;

    public CognitoHelper(Context context) {
        String userPoolId = "ap-south-1_7WsFdrewD";
        String clientId = "1tprrigjah604sr99jr4pkavlq";
        //  String clientSecret = "n"; // Optional, depends on your setup
        Regions region = Regions.AP_SOUTH_1;


        userPool = new CognitoUserPool(context, userPoolId, clientId,null, region);
    }

    public CognitoUserPool getUserPool() {
        return userPool;
    }
}
