package com.kyc.core.utils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class DateTimeUtils {

    public static String getCurrentDateTime() {
        Date dt = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(dt);
    }

    public static String getCurrentDateYYYYMMDD() {
        Date dt = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(dt);
    }

    public static String getCurrentDateDDMMYYYY() {
        Date dt = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        return sdf.format(dt);
    }

    public static String getIstTimeStamp() {
        TimeZone tz = TimeZone.getTimeZone("IST");
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        df.setTimeZone(tz);
        return df.format(new Date());
    }

    public static String getIsoDateIstNumericValues() {
        TimeZone tz = TimeZone.getTimeZone("IST");
        DateFormat df = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        df.setTimeZone(tz);
        return df.format(new Date());
    }

    public static String getCurrentDateTimeNanoSec() {
        Date dt = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss:SSS");
        return sdf.format(dt);
    }

    public static String getCurrentDateyyyyMMdd() {
        Date dt = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return sdf.format(dt);
    }

    public static String generateTxnIdWithDateTime() {
        Date dt = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm");
        return sdf.format(dt);
    }

    public static String compareTwoDates(Date FromorToDate, Date CurrentDate) {
        Date fromtoDate = getZeroTimeDate(FromorToDate);
        Date currentDate = getZeroTimeDate(CurrentDate);
        if (fromtoDate.before(currentDate)) {
            return "before";
        }
        if (fromtoDate.after(currentDate)) {
            return "after";
        }
        return "equal";
    }

    private static Date getZeroTimeDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        date = calendar.getTime();
        return date;
    }

    public static String addMinutesToCurrentTime(int minutes) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, minutes);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy hh:mm:ss a");
        return sdf.format(calendar.getTime());
    }

    public static boolean isPastTime(String dateTimeStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy hh:mm:ss a");
            Date dateTime = sdf.parse(dateTimeStr);
            Date now = new Date();
            return dateTime.before(now);
        } catch (Exception e) {
            return true; // If parsing fails, consider it expired for safety
        }
    }

}
