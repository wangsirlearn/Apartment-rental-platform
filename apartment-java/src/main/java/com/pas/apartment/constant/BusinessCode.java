package com.pas.apartment.constant;

public class BusinessCode {
    public static final int SUCCESS = 200;
    public static final int CREATED = 201;
    
    public static final int PARAM_ERROR = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    
    public static final int PHONE_EXISTS = 1001;
    public static final int PHONE_NOT_EXISTS = 1002;
    public static final int INVALID_CODE = 1003;
    public static final int CODE_EXPIRED = 1004;
    
    public static final int ROOM_NOT_EXISTS = 2001;
    public static final int ROOM_NOT_AVAILABLE = 2002;
    public static final int APARTMENT_NOT_EXISTS = 2003;
    
    public static final int APPOINTMENT_NOT_EXISTS = 3001;
    public static final int APPOINTMENT_EXISTS = 3002;
    public static final int APPOINTMENT_CANNOT_CANCEL = 3003;
    
    public static final int CONTRACT_NOT_EXISTS = 4001;
    public static final int CONTRACT_EXISTS = 4002;
    
    public static final int SYSTEM_ERROR = 5000;
}