package http;

public enum RoutePath {
    ROOT("/"),
    INDEX("/index.html"),
    SIGNUP("/user/signup"),
    LOGIN("/user/login"),
    LOGIN_FAILED("/user/login_failed.html"),
    USER_LIST("/user/userList"),
    USER_LIST_PAGE("/user/list.html"),
    LOGIN_PAGE("/user/login.html");

    private final String path;

    RoutePath(String path) {
        this.path = path;
    }

    public String value() {
        return path;
    }
}
