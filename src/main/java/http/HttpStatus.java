package http;

import java.util.Arrays;

public enum HttpStatus {
    OK(200, "200 OK"),
    FOUND(302, "302 FOUND"),
    NOT_FOUND(404, "404 NOT FOUND");

    private int code;
    private String message;
    HttpStatus(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static HttpStatus from(String name) {
        return Arrays.stream(HttpStatus.values()).
                filter(m -> m.message.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid HTTP status: " + name));
    }

    @Override
    public String toString() {
        return this.message;
    }
}
