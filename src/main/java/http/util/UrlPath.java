package http.util;

public enum UrlPath {
    ROOT("/"),
    INDEX("/index.html"),
    USER_SIGNUP("/user/signup"),
    USER_LOGIN("/user/login"),
    USER_LIST("/user/userList"),
    LIST("/user/list.html"),
    LOGIN("/user/login.html"),
    LOGIN_FAILED("/user/login_failed.html");

    private final String path;

    UrlPath(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}
