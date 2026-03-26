package com.example.shramshakti.constant;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefManager {

    SharedPreferences pref;
    SharedPreferences.Editor editor;
    Context _context;

    // shared pref mode
    int PRIVATE_MODE = 0;

    // Shared preferences file name
    private static final String PREF_NAME = "androidhive-welcome";

    private static final String IS_FIRST_TIME_LAUNCH = "IsFirstTimeLaunch";

    private static final String IS_LOING="loginTest";
    private static final String User_id="user_id";
    private static final String Username="user_name";
    private static final String Fullname="user_fullname";
    private static final String Profile_pic="user_avatar";
    private static final String BackImage="user_cover";
    private static final String User_email="user_email";
    private static final String Birthday_date="user_birthday";
    private static final String User_birthmonth="user_birthmonth";
    private static final String User_birthyear="user_birthyear";
    private static final String User_gender="user_gender";
    private static final String User_Phone="User_Phone";
    private static final String User_type="User_Type";
    private static final String User_Firstname="User_first";
    private static final String User_Lastname="User_name";
    private static final String User_Address="User_Address";
    private static final String User_Bus_address="User_Bus_address";
    private static final String User_Bus_Info="User_Bus_Info";
    private static final String User_Taxid="User_Taxid";
    private static final String User_Pakageid="Package_id";
    private static final String User_IDNumber="User_IDNumber";
    private static final String User_Bank_Name="User_Bank_Name";
    private static final String User_BankAddress="User_BankAddress";
    private static final String User_Account="User_Account";
    private static final String User_IFSC="User_IFSC";
    private static final String User_Catid="User_Catid";
    private static final String User_City="User_City";
    private static final String User_Pincode="User_pincode";
    private static final String User_Shopname="User_Shopname";
    private static final String User_GST="User_GST";
    private static final String User_Firebase="User_firebase";
    private static final String User_State="User_State";
    private static final String Truck_Type="Truck_Type";
    private static final String Truck_Load="Truck_Load";
    private static final String Truck_Number="Truck_Load";
    private static final String Shop_Number="Shop_Number";
    private static final String Shop_Name="Shop_Name";
    private static final String User_language="User_laguage";
    private static final String User_facility="User_facility";
    private static final String User_about="User_about";
    private static final String User_reffral="User_reffral";
    private static final String User_Group="User_Group";
    private static final String User_Exp="User_Exp";

    private static final String User_Notification="User_Notification";


    public PrefManager(Context context) {
        this._context = context;
        pref = _context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void setFirstTimeLaunch(boolean isFirstTime) {
        editor.putBoolean(IS_FIRST_TIME_LAUNCH, isFirstTime);
        editor.commit();
    }
    public void setTruck_Type(String  truck_type) {
        editor = pref.edit();
        editor.putString(Truck_Type, truck_type);
        editor.commit();
    }
    public void setUser_reffral(String  truck_type) {
        editor = pref.edit();
        editor.putString(User_reffral, truck_type);
        editor.commit();
    }
    public void setUser_facility(String  user_facility) {
        editor = pref.edit();
        editor.putString(User_facility, user_facility);
        editor.commit();
    }
    public void setUser_about(String  user_about) {
        editor = pref.edit();
        editor.putString(User_facility, user_about);
        editor.commit();
    }

    public void setShop_Name(String  shop_Name) {
        editor = pref.edit();
        editor.putString(Shop_Name, shop_Name);
        editor.commit();
    }
    public void setShop_Number(String  shop_number) {
        editor = pref.edit();
        editor.putString(Shop_Number, shop_number);
        editor.commit();
    }
    public void setTruck_Load(String  truck_load) {
        editor = pref.edit();
        editor.putString(Truck_Load, truck_load);
        editor.commit();
    }
    public void setTruck_Number(String  truck_number) {
        editor = pref.edit();
        editor.putString(Truck_Number, truck_number);
        editor.commit();
    }
    public void setUser_language(String isFirstTime) {
        editor = pref.edit();
        editor.putString(User_language, isFirstTime);
        editor.commit();
    }

    public void setUser_Firebase(String Firebase) {
        editor = pref.edit();
        editor.putString(User_Firebase, Firebase);
        editor.commit();
    }
    public void setUser_State(String State) {
        editor = pref.edit();
        editor.putString(User_State, State);
        editor.commit();
    }


    public boolean isFirstTimeLaunch() {
        return pref.getBoolean(IS_FIRST_TIME_LAUNCH, true);
    }

    public String GetuserFirebase() {
        return pref.getString(User_Firebase, "null");
    }

    public String GetUserFacility() {
        return pref.getString(User_facility, "null");
    }

    public String GetUserReffral() {
        return pref.getString(User_reffral, "null");
    }

    public String GetUserAbout() {
        return pref.getString(User_about, "null");
    }

    public String GetShopname() {
        return pref.getString(Shop_Name, "null");
    }
    public String GetShopnumber() {
        return pref.getString(Shop_Number, "null");
    }
    public String Get_TruckType() {
        return pref.getString(Truck_Type, "null");
    }
    public String Get_TrukNumber() {
        return pref.getString(Truck_Number, "null");
    }
    public String Get_TrukLoad() {
        return pref.getString(Truck_Load, "null");
    }
    public String Getuserlanguage() {
        return pref.getString(User_language, "en");
    }
    public int isUserid() {
        return pref.getInt(User_id, 0);
    }
    public String getUser_Taxid() {
        return pref.getString(User_Taxid, "null");
    }
    public String getUser_State() {
        return pref.getString(User_State, "null");
    }
    public String getUser_IDNumber() {
        return pref.getString(User_IDNumber, "null");
    }
    public String getUser_Account() {
        return pref.getString(User_Account, "null");
    }
    public String getUser_IFSC() {
        return pref.getString(User_IFSC, "null");
    }
    public boolean getUser_Notification() {
        return pref.getBoolean(User_Notification, true);
    }

    public String getUser_GST() {
        return pref.getString(User_GST, "null");
    }

    public String getUser_type() {
        return pref.getString(User_type, "null");
    }
    public String getUser_BankAddress() {
        return pref.getString(User_BankAddress, "null");
    }
    public String getUser_Bank_Name() {
        return pref.getString(User_Bank_Name, "null");
    }
    public String getUser_Bus_Info() {
        return pref.getString(User_Bus_Info, "null");
    }
    public String getUser_Address() {
        return pref.getString(User_Address, "null");
    }

    public String getUser_City() {
        return pref.getString(User_City, "null");
    }

    public String getUser_Pincode() {
        return pref.getString(User_Pincode, "null");
    }

    public String getUser_Shopname() {
        return pref.getString(User_Shopname, "null");
    }


    public String getUser_Pakageid() {
        return pref.getString(User_Pakageid, "null");
    }
    public String getFirstname() {
        return pref.getString(User_Firstname, "null");
    }
    public String getUser_Lastname() {
        return pref.getString(User_Lastname, "null");
    }
    public String getUser_Bus_address() {
        return pref.getString(User_Bus_address, "null");
    }
    public String getUsername() {
        return pref.getString(Username, "null");
    }
    public String getUser_email() {
        return pref.getString(User_email, "null");
    }
    public String getUser_Phone() {
        return pref.getString(User_Phone, "null");
    }

    public String getUserGroup() {return pref.getString(User_Group, "null");}
    public String getUserExp() {return pref.getString(User_Exp, "null");}
    public String getFullname() {return pref.getString(Fullname, "null");}


    public String getUser_gender() {
        return pref.getString(User_gender, "null");
    }
    public String getUser_birthmonth() {
        return pref.getString(User_birthmonth, "null");
    }
    public String getUser_birthyear() {
        return pref.getString(User_birthyear, "null");
    }
    public String getBirthday_date() {
        return pref.getString(Birthday_date, "null");
    }
    public String getProfile_pic() {
        return pref.getString(Profile_pic, "null");
    }
    public int getUser_id() {
        return pref.getInt(User_id, 0);
    }

    public String getUser_Catid() {
        return pref.getString(User_Catid, "null");
    }
    public  void setlogin(String test)
    {
        editor = pref.edit();
        editor.putString(IS_LOING,test);
        editor.commit();
    }


    public  void setUser_IDNumber(String test)
    {
        editor = pref.edit();
        editor.putString(User_IDNumber,test);
        editor.commit();
    }

    public  void setUser_Notification(boolean notification)
    {
        editor = pref.edit();
        editor.putBoolean(User_IDNumber,notification);
        editor.commit();
    }
    public  void setUser_GST(String test)
    {editor = pref.edit();
        editor.putString(User_GST,test);
        editor.commit();
    }
    public  void setUser_City(String city)
    {editor = pref.edit();
        editor.putString(User_City,city);
        editor.commit();
    }
    public  void setUser_Shopname(String sope)
    {
        editor = pref.edit();
        editor.putString(User_Shopname,sope);
        editor.commit();
    }
    public  void setUser_Pincode(String test)
    {editor = pref.edit();
        editor.putString(User_Pincode,test);
        editor.commit();
    }
    public  void setUser_IFSC(String test)
    {editor = pref.edit();
        editor.putString(User_IFSC,test);
        editor.commit();
    }
    public  void setUser_Catid(String test)
    {editor = pref.edit();
        editor.putString(User_Catid,test);
        editor.commit();
    }
    public  void setUser_Account(String test)
    {editor = pref.edit();
        editor.putString(User_Account,test);
        editor.commit();
    }
    public  void setUser_BankAddress(String test)
    {editor = pref.edit();
        editor.putString(User_BankAddress,test);
        editor.commit();
    }
    public  void setUser_Bank_Name(String test)
    {
        editor = pref.edit();
        editor.putString(User_Bank_Name,test);
        editor.commit();
    }
    public  void setUser_Address(String address)
    {
        editor = pref.edit();
        editor.putString(User_Address,address);
        editor.commit();
    }
    public  void setUser_Taxid(String address)
    {
        editor = pref.edit();
        editor.putString(User_Taxid,address);
        editor.commit();
    }
    public  void setUser_Bus_Info(String address)
    {
        editor = pref.edit();
        editor.putString(User_Bus_Info,address);
        editor.commit();
    }
    public  void setUser_Bus_address(String busadress) {
        editor = pref.edit();
        editor.putString(User_Bus_address,busadress);
        editor.commit();
    }
    public void setUser_id(int user_id) {
        editor = pref.edit();
        editor.putInt(User_id,user_id);
        editor.commit();
    }

    public void setclear() {
        editor.clear();
        editor.commit();
    }


    public void setUsername(String username)
    {
        editor = pref.edit();
        editor.putString(Username,username);
        editor.commit();
    }

    public void setUserGroup(String userGroup)
    {
        editor = pref.edit();
        editor.putString(User_Group,userGroup);
        editor.commit();
    }
    public void setUserExp(String userExp)
    {
        editor = pref.edit();
        editor.putString(User_Exp,userExp);
        editor.commit();
    }



    public void setUser_Pakageid(String User_Pakagei)
    {
        editor = pref.edit();
        editor.putString(User_Pakageid,User_Pakagei);
        editor.commit();
    }

    public void setUser_type(String user_type)
    {
        editor = pref.edit();
        editor.putString(User_type,user_type);
        editor.commit();
    }
    public void setUser_Firstname(String user_id)
    {
        editor = pref.edit();
        editor.putString(User_Firstname,user_id);
        editor.commit();
    }
    public void setUser_Lastname(String user_id)
    {
        editor = pref.edit();
        editor.putString(User_Lastname,user_id);
        editor.commit();
    }
    public void setUser_Phone(String Phone)
    {
        editor = pref.edit();
        editor.putString(User_Phone,Phone);
        editor.commit();
    }
    public void setFullname(String fullname)
    {
        editor = pref.edit();
        editor.putString(Fullname,fullname);
        editor.commit();
    }
    public void setProfile_pic(String profile_pic)
    {
        editor = pref.edit();
        editor.putString(Profile_pic,profile_pic);
        editor.commit();
    }
    public void setBackimage(String backimage)
    {
        editor = pref.edit();
        editor.putString(BackImage,backimage);
        editor.commit();
    }
    public void setEmail(String email)
    {
        editor = pref.edit();
        editor.putString(User_email,email);
        editor.commit();
    }
    public void setUser_birthday(String birthday_date)
    {
        editor = pref.edit();
        editor.putString(Birthday_date,birthday_date);
        editor.commit();
    }
    public void setUser_birthmonth(String user_birthmonth)
    {
        editor.putString(User_birthmonth,user_birthmonth);
        editor.commit();
    }
    public void setUser_birthyear(String user_birthyear)
    {
        editor.putString(User_birthyear,user_birthyear);
        editor.commit();
    }
    public void setUser_gender(String user_gender)
    {
        editor.putString(User_gender,user_gender);
        editor.commit();
    }

    public String getlogin() {
        return pref.getString(IS_LOING,"null");
    }

}
