package http;

import java.util.Arrays;

public enum HttpHeader {
    CONTENT_TYPE("Content-Type"),
    CONTENT_LENGTH("Content-Length"),
    LOCATION("Location"),
    SET_COOKIE("Cookie"),
    COOKIE("Cookie"),
    ACCEPT("Accept");

    private String name;

    HttpHeader(String value) {
        this.name = value;
    }

    public static HttpHeader from(String header) {
        return Arrays.stream(HttpHeader.values())
                .filter(m -> m.name.equals(header))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid HTTP header: " + header));
    }
}
