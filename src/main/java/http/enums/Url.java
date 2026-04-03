package http.enums;

public enum Url {
    INDEX("/index.html"),
    SIGNUP("/user/signup"),
    LOGIN("/user/login"),
    LIST("/user/list.html"),
    LOGIN_FAILED("/user/login_failed.html");

    private final String path;

    Url(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
