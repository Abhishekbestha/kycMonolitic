package com.kyc.core.utils;

public class NumberUtils {

    public static double roundToNDecimals(Object value, int decimals) {
        try {
            double parsedValue;

            if (value instanceof Number) {
                parsedValue = ((Number) value).doubleValue();
            } else if (value instanceof String) {
                parsedValue = Double.parseDouble((String) value);
            } else {
                return 0.0; // or throw IllegalArgumentException
            }

            double scale = Math.pow(10, decimals);
            return Math.round(parsedValue * scale) / scale;
        } catch (Exception e) {
            return 0.0; // or Double.NaN if you want to indicate parsing failed
        }
    }
}
