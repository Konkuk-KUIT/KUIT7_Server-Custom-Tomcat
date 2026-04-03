package http;

import java.util.Arrays;

public enum URL {
    HOME("/index.html"),
    USER_CREATE("/user/signup"),
    USER_LOGIN("/user/login.html"),
    USER_LIST("/user/list.html"),
    LOGIN_FAILED("/user/login_failed.html");

    private String name;

    URL(String url) {
        this.name = url;
    }

    public URL from(String path) {
        return Arrays.stream(URL.values())
                .filter(m -> m.name.equals(path))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid URL: " + path));
    }

    @Override
    public String toString() {
        return this.name;
    }
}
