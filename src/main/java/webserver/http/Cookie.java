package webserver.http;

public enum Cookie {
    LOGIN("logined=true");

    private final String value;

    Cookie(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
