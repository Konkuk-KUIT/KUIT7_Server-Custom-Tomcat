package http.enums;

public enum ContentType {
    TEXT_HTML("text/html"),
    TEXT_CSS("text/css");

    private final String value;

    ContentType(String value) { this.value = value; }
    public String getValue() { return value; }
}