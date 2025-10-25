package com.kyc.utils.enums;

public enum Verification {
    MO,// Mobile
    EM, //Email
    NT, //National ID
    SN, //Serial Number
    MO_EM_SN_NT,//Mobile + Email + National ID + Serial Numbe
    MO_SN_NT, //Mobile + National ID + Serial Number
    EM_SN_NT //Email + National ID + Serial Number
}
