package webserver.http;

public enum Url {
    ROOT("/"),
    INDEX("/index.html"),
    SIGNUP("/user/signup"),
    LOGIN("/user/login"),
    LOGIN_FAIL("/user/login_failed.html"),
    LOGIN_PAGE("/user/login.html"),
    USER_LIST("/user/userList");

    private final String path;

    Url(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
