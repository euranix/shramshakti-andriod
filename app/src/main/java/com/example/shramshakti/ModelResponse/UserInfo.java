package com.example.shramshakti.ModelResponse;

public class UserInfo {

    private String receipt_number;
    private String date_time;
    private String member_name;
    private String member_mobile_number;
    private String collection_amount;

    public String getReceipt_number() {
        return receipt_number;
    }

    public void setReceipt_number(String receipt_number) {
        this.receipt_number = receipt_number;
    }

    public String getDate_time() {
        return date_time;
    }

    public void setDate_time(String date_time) {
        this.date_time = date_time;
    }

    public String getMember_name() {
        return member_name;
    }

    public void setMember_name(String member_name) {
        this.member_name = member_name;
    }

    public String getMember_mobile_number() {
        return member_mobile_number;
    }

    public void setMember_mobile_number(String member_mobile_number) {
        this.member_mobile_number = member_mobile_number;
    }

    public String getCollection_amount() {
        return collection_amount;
    }

    public void setCollection_amount(String collection_amount) {
        this.collection_amount = collection_amount;
    }
}
