package http;

public enum HttpMethod {
    GET,
    POST,
    UNKNOWN;

    public static HttpMethod from(String value) {
        if (value == null) {
            return UNKNOWN;
        }

        try {
            return HttpMethod.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }

    public boolean isGet() {
        return this == GET;
    }

    public boolean isPost() {
        return this == POST;
    }
}
