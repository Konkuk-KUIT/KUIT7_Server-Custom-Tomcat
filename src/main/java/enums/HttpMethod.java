package enums;

public enum HttpMethod {
    GET,
    POST,
    PUT,
    DELETE;

    public static HttpMethod parse(String method) {
        return HttpMethod.valueOf(method.toUpperCase());
    }
}
