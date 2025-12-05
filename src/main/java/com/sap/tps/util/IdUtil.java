package com.sap.tps.util;


import java.net.InetAddress;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

public class IdUtil {
    private static String LOCAL_IP_23 = null;
    private static int[] SEQUENCE_NUMBER = new int[1];
    private static SimpleDateFormat FORMATTER = new SimpleDateFormat("yyMMddHHmmssSSS");

    private IdUtil() {
    }

    public static String fetchLocalIP23() {
        if (LOCAL_IP_23 == null) {
            try {
                byte[] ips = InetAddress.getLocalHost().getAddress();
                int ip2 = Byte.valueOf(ips[2]).intValue();
                ip2 = ip2 < 0 ? 256 + ip2 : ip2;
                String cip2 = Integer.toHexString(ip2 & 15);
                int ip3 = Byte.valueOf(ips[3]).intValue();
                ip3 = ip3 < 0 ? 256 + ip3 : ip3;
                String cip3 = ip3 > 15 ? Integer.toHexString(ip3) : "0" + Integer.toHexString(ip3);
                LOCAL_IP_23 = cip2 + cip3;
            } catch (Exception var5) {
                LOCAL_IP_23 = "000";
            }
        }

        return LOCAL_IP_23;
    }

    public static String fetchGMTTimestamp() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        return FORMATTER.format(ts);
    }

    private static String fetchSequence() {
        int seqNo = 0;
        synchronized(SEQUENCE_NUMBER) {
            seqNo = (SEQUENCE_NUMBER[0] + 1) % 100000;
            SEQUENCE_NUMBER[0] = seqNo;
        }

        if (seqNo < 10) {
            return "0000" + seqNo;
        } else if (seqNo < 100) {
            return "000" + seqNo;
        } else if (seqNo < 1000) {
            return "00" + seqNo;
        } else {
            return seqNo < 10000 ? "0" + seqNo : "" + seqNo;
        }
    }

    public static String generateId() {
        String var10000 = fetchGMTTimestamp();
        return "z" + var10000 + fetchSequence() + fetchLocalIP23();
    }

    public static void _removed_main(String[] args) {
        int a = Integer.parseInt(args[0]);
        long beg = System.currentTimeMillis();

        for(int i = 0; i < a; ++i) {
        }

        long total = System.currentTimeMillis() - beg;
    }

    public static String getTimeStampStringForZid(Timestamp currentDate, int dayAfter) {
        currentDate = DateUtil.dayAdd(currentDate, dayAfter);
        return "z" + FORMATTER.format(currentDate);
    }

    public static String getTimeStampStringForZid(int dayAfter) {
        Timestamp currentDate = new Timestamp(System.currentTimeMillis());
        return getTimeStampStringForZid(currentDate, dayAfter);
    }
}
