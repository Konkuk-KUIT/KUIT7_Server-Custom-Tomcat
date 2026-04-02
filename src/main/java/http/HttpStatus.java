package http;

public enum HttpStatus {
    OK(200, "Ok"),
    FOUND(302, "Found"),
    NOT_FOUND(404, "Not found");

    private int code;
    private String message;

    HttpStatus(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getHttpStatus() {
        return code + " " + message;
    }
}
