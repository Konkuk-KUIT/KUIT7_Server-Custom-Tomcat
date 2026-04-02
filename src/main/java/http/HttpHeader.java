package http;

public enum HttpHeader {

    CONTENT_TYPE("Content-Type"),
    CONTENT_LENGTH("Content-Length"),
    LOCATION("Location"),
    SET_COOKIE("Set-Cookie"),
    COOKIE("Cookie"),
    HOST("Host");

    private String key;

    HttpHeader(String key) {
        this.key = key;
    }

    public static HttpHeader of(String key) {
        for(HttpHeader h : values()) {
            if(h.key.equalsIgnoreCase(key))
                return h;
        }
        return null;
    }

    public String getKey() {
        return key;
    }
}
