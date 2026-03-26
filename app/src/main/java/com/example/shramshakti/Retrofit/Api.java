package com.example.shramshakti.Retrofit;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface Api {

    @FormUrlEncoded
    @POST ("login.php")
    Call<Object> login (
            @Field("contact") String contact,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST ("update_print.php")
    Call<Object> Update_Print_Status (
            @Field("user_id") String user_id
    );

    @FormUrlEncoded
    @POST ("check_passcode.php")
    Call<Object> login_Passcode (
            @Field("contact") String contact,
            @Field("password") String password
    );

    @GET("get_user_data.php")
    Call<Object> getUsers();

    @FormUrlEncoded
    @POST ("add_transcation.php")
    Call<Object> addTransaction(
            @Field("los_name") String los_name,
            @Field("member_name") String member_name,
            @Field("member_id") String member_id,
            @Field("collection_amount") String collection_amount,
            @Field("payment_mode") String payment_mode,
            @Field("receipt_number") String receipt_number,
            @Field("member_mobile_number") String member_mobile_number,
            @Field("los_location") String los_location,
            @Field("lat_lon") String lat_lon,
            @Field("collection_type") String collection_type
    );
}