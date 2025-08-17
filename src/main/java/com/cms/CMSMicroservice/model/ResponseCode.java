package com.cms.CMSMicroservice.model;

public class ResponseCode {

    public static final int SUCCESS = 0;
    public static final int NOT_FOUND = -1;
    public static final int FAILURE = -2;
    public static final int TRANSACTION_FRAUD = -3;
    
    public static final int CARD_NOT_FOUND = 1001;
    public static final int CARD_INACTIVE = 1002;
    public static final int CARD_EXPIRED = 1003;
    public static final int ACCOUNT_NOT_FOUND = 2001;
    public static final int ACCOUNT_INACTIVE = 2002;
    public static final int INSUFFICIENT_BALANCE = 2003;


    public static final String getDescription(int code) {
        if (code == SUCCESS) {
            return "Success";
        } else if (code == NOT_FOUND) {
            return "Not Found";
        }else if (code == FAILURE) {
            return "General error";
        }else if (code == TRANSACTION_FRAUD) {
            return "Transaction Fraud";
        } else if (code == CARD_NOT_FOUND) {
            return "Card not found";
        } else if (code == CARD_INACTIVE) {
            return "Card is inactive";
        } else if (code == CARD_EXPIRED) {
            return "Card is expired";
        } else if (code == ACCOUNT_NOT_FOUND) {
            return "Account not found";
        } else if (code == ACCOUNT_INACTIVE) {
            return "Account is inactive";
        } else if (code == INSUFFICIENT_BALANCE) {
            return "Insufficient account balance";
        } else {
            return "Unknown error code";
        }
    }
}

