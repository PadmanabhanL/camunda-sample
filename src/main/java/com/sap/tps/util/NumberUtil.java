package com.sap.tps.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumberUtil {
    public static double roundNumber(double number, String pattern) {
        int numDecimals = 0;
        int offset = pattern.indexOf(".");
        if (offset > -1) {
            numDecimals = pattern.substring(offset + 1, pattern.length()).length();
        }

        return roundNumber(number, numDecimals);
    }

    public static double roundNumber(double number, int numDecimals) {
        BigDecimal newNumber = roundNumber(new BigDecimal(String.valueOf(number)), numDecimals);
        return newNumber.doubleValue();
    }

    public static double roundNumber(double number, int numDecimals, int rm) {
        BigDecimal newNumber = roundNumber(new BigDecimal(String.valueOf(number)), numDecimals, rm);
        return newNumber.doubleValue();
    }

    public static BigDecimal roundNumber(BigDecimal number, int numDecimals) {
        if (number == null) {
            return null;
        } else {
            BigDecimal newNumber = number.setScale(numDecimals, RoundingMode.HALF_UP);
            return newNumber;
        }
    }

    public static BigDecimal roundNumber(BigDecimal number, int numDecimals, int rm) {
        if (number == null) {
            return null;
        } else {
            int sign = 1;
            if (number.doubleValue() < (double)0.0F) {
                sign = -1;
            }

            BigDecimal newNumber = number.abs().setScale(numDecimals, RoundingMode.valueOf(rm));
            return newNumber.multiply(BigDecimal.valueOf((long)sign));
        }
    }

    public static double multiply(double d1, double d2, int precision, int rm) {
        double sign1 = d1 < (double)0.0F ? (double)-1.0F : (double)1.0F;
        double sign2 = d2 < (double)0.0F ? (double)-1.0F : (double)1.0F;
        double absProduct = (new BigDecimal(String.valueOf(d1))).abs().multiply((new BigDecimal(String.valueOf(d2))).abs()).setScale(precision, RoundingMode.valueOf(rm)).doubleValue();
        return absProduct * sign1 * sign2;
    }

    public static double multiply(double d1, double d2, int precision) {
        return multiply(d1, d2, precision, 4);
    }

    public static BigDecimal multiply(BigDecimal d1, BigDecimal d2, int precision, int rm) {
        if (d1 != null && d2 != null) {
            double sign1 = d1.doubleValue() < (double)0.0F ? (double)-1.0F : (double)1.0F;
            double sign2 = d2.doubleValue() < (double)0.0F ? (double)-1.0F : (double)1.0F;
            BigDecimal absProduct = d1.abs().multiply(d2.abs()).setScale(precision, RoundingMode.valueOf(rm));
            return absProduct.multiply(BigDecimal.valueOf(sign1)).multiply(BigDecimal.valueOf(sign2));
        } else {
            String s = "0";
            if (precision > 0) {
                s = s + ".";
            }

            for(int i = 0; i < precision; ++i) {
                s = s + "0";
            }

            return new BigDecimal(s);
        }
    }

    public static BigDecimal multiply(BigDecimal d1, BigDecimal d2, int precision) {
        return multiply(d1, d2, precision, 4);
    }

    public static BigDecimal divide(BigDecimal d1, BigDecimal d2) {
        if (d2.doubleValue() == (double)0.0F) {
            throw new ArithmeticException("Divide by zero");
        } else {
            return new BigDecimal(String.valueOf(d1.doubleValue() / d2.doubleValue()));
        }
    }

    public static double divide(double d1, double d2, int precision, int rm) {
        double sign1 = d1 < (double)0.0F ? (double)-1.0F : (double)1.0F;
        double sign2 = d2 < (double)0.0F ? (double)-1.0F : (double)1.0F;
        double absQuotient = (new BigDecimal(String.valueOf(d1))).abs().divide((new BigDecimal(String.valueOf(d2))).abs(), precision, RoundingMode.valueOf(rm)).doubleValue();
        return absQuotient / sign1 / sign2;
    }

    public static double divide(double d1, double d2, int precision) {
        return divide(d1, d2, precision, 4);
    }

    public static BigDecimal divide(BigDecimal d1, BigDecimal d2, int precision) {
        return divide(d1, d2, precision, 4);
    }

    public static BigDecimal divide(BigDecimal d1, BigDecimal d2, int precision, int rm) {
        if (d1 != null && d2 != null) {
            double sign1 = d1.doubleValue() < (double)0.0F ? (double)-1.0F : (double)1.0F;
            double sign2 = d2.doubleValue() < (double)0.0F ? (double)-1.0F : (double)1.0F;
            BigDecimal absQuotient = d1.abs().divide(d2.abs(), precision, RoundingMode.valueOf(rm));
            return absQuotient.divide(BigDecimal.valueOf(sign1), precision, RoundingMode.valueOf(rm)).divide(BigDecimal.valueOf(sign2), precision, RoundingMode.valueOf(rm));
        } else {
            String s = "0";
            if (precision > 0) {
                s = s + ".";
            }

            for(int i = 0; i < precision; ++i) {
                s = s + "0";
            }

            return new BigDecimal(s);
        }
    }
}
