package com.sap.tps.util;


import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Period;
import java.util.*;

public class DateUtil {
    public static String FORMAT_DATE_DEFAULT = "yyyy-MM-dd";
    public static String FORMAT_DATE_US = "MM/dd/yyyy";
    public static String FORMAT_DATE_NONUS = "dd/MM/yyyy";
    public static String FORMAT_TIME_DEFAULT = " hh:mm a";
    public static String FORMAT_TIME_12HR = " hh:mm a";
    public static String FORMAT_TIME_24HR = " HH:mm";
    public static String FORMAT_TIME_FULL = " hh:mm:ss a z";
    public static String FORMAT_TIME_FULL_24 = " HH:mm:ss z";
    public static String FORMAT_DATE_TIME_DEFAULT;
    public static String FORMAT_DATE_TIME_FULL;
    public static String FORMAT_DATE_TIME_FULL_24;
    public static final long MS_PER_DAY = 86400000L;
    public static final long MS_PER_HOUR = 3600000L;
    public static final long MS_PER_MINUTE = 60000L;
    public static final long MS_PER_WEEK = 604800000L;
    public static final int DAY_SUN = 1;
    public static final int DAY_MON = 2;
    public static final int DAY_TUE = 3;
    public static final int DAY_WED = 4;
    public static final int DAY_THU = 5;
    public static final int DAY_FRI = 6;
    public static final int DAY_SAT = 7;

    private DateUtil() {
    }

    public static Timestamp dayAdd(Timestamp ddate, int days) {
        if (ddate == null) {
            return null;
        } else {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(ddate.getTime());
            cal.add(5, days);
            return new Timestamp(cal.getTimeInMillis());
        }
    }



    public static Timestamp swap(Timestamp... args) {
        return args[0];
    }

    static {
        FORMAT_DATE_TIME_DEFAULT = FORMAT_DATE_DEFAULT + FORMAT_TIME_DEFAULT;
        FORMAT_DATE_TIME_FULL = FORMAT_DATE_DEFAULT + FORMAT_TIME_FULL;
        FORMAT_DATE_TIME_FULL_24 = FORMAT_DATE_DEFAULT + FORMAT_TIME_FULL_24;
    }
}