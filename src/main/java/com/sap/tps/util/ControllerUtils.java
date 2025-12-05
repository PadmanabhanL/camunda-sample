package com.sap.tps.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class ControllerUtils {

    public static final Gson gson = new GsonBuilder().registerTypeAdapter(Timestamp.class, newTimestampAdapter()).create();

    private static final String timestampFormat = "yyyy-MM-dd HH:mm:ss.SSS";

    public static TypeAdapter<Timestamp> newTimestampAdapter() {
        return new TypeAdapter<>() {

            @Override
            public void write(JsonWriter out, Timestamp value) throws IOException {
                if (value == null) {
                    out.value((String) null);
                } else {
                    out.value(DateTimeFormatter.ofPattern(timestampFormat)
                            .format(value.toInstant()
                                    .atZone(ZoneOffset.UTC)));
                }
            }

            @Override
            public Timestamp read(JsonReader in) throws IOException {
                String value = in.nextString();
                if (value == null) {
                    return null;
                }
                Date dt = parseTimestamp(value);
                return new Timestamp(dt.getTime());
            }
        };
    }

    public static Date parseTimestamp(String value) {
        if (value == null) {
            return null;
        }

        return Timestamp.from(ZonedDateTime.parse(value + " +0000", DateTimeFormatter.ofPattern(timestampFormat + " Z")).toInstant());
    }
}
