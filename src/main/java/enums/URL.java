package enums;

public enum URL {

    ROOT("/"),
    INDEX("/index.html"),
    SIGNUP("/user/signup.html"),
    LOGIN("/user/login.html"),
    USER_LIST("/user/list.html"),
    LOGIN_FAILED("/user/login_failed.html");

    private final String path;

    URL(String path) {
        this.path = path;
    }
}
