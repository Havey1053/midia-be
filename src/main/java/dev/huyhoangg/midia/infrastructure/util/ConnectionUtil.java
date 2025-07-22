package dev.huyhoangg.midia.infrastructure.util;

import graphql.relay.*;

import java.util.Base64;

public class ConnectionUtil {
    private ConnectionUtil() {}

    public static ConnectionCursor connectionCursor(String key) {
        var encodedKey = Base64.getEncoder().encodeToString(key.getBytes());
        return new DefaultConnectionCursor(encodedKey);
    }

    public static String getValueFromConnectionCursor(ConnectionCursor cursor) {
        var decodedKey = Base64.getDecoder().decode(cursor.getValue());
        return new String(decodedKey);
    }

    public static ConnectionCursor encodeOffset(Integer offset) {
        var encodedKey = Base64.getEncoder().encodeToString(offset.toString().getBytes());
        return new DefaultConnectionCursor(encodedKey);
    }

    public static Integer getOffsetFromConnectionCursor(String cursorValue) {
        var decodedKey = Base64.getDecoder().decode(cursorValue);
        return Integer.parseInt(new String(decodedKey));
    }

    public static String getCursorValueFromConnectionCursor(String cursorValue) {
        if (cursorValue == null) return null;

        var decodedKey = Base64.getDecoder().decode(cursorValue);
        return new String(decodedKey);
    }
}
