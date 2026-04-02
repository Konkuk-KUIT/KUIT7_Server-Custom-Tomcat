package http.enums;

public enum HttpMethod {
    GET, POST;

    public boolean isEqual(String method) {
        return this.name().equals(method);
    }
}