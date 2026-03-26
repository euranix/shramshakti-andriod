package com.example.shramshakti.constant;

import android.util.Base64;
import org.json.JSONException;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;

public class JWTUtils {

    public static JSONObject decodeJWT(String jwtToken) {
        try {
            String[] parts = jwtToken.split("\\."); // Split JWT into 3 parts
            if (parts.length < 2) {
                throw new IllegalArgumentException("Invalid JWT Token");
            }

            String payload = parts[1]; // Extract Payload
            byte[] decodedBytes = Base64.decode(payload, Base64.URL_SAFE);
            String decodedPayload = new String(decodedBytes, StandardCharsets.UTF_8);

            return new JSONObject(decodedPayload); // Convert to JSON Object
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
        return null;
    }
}
