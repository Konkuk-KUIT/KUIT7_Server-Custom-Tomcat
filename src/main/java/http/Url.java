package http;

public enum Url {

    DEFAULT("/", "/index.html"),
    INDEX("/index.html", "/index.html"),
    LOGIN("/user/login.html", "/user/login.html"),
    LOGIN_FORM("/user/login", "/user/login.html"),
    LOGIN_FAILED("/user/login_failed.html", "/user/login_failed.html"),
    USER_LIST("/user/userList", "/user/list.html"),
    USER_LIST_LOGIN("/user/list.html", "/user/list.html"),
    USER_SIGNUP_FORM("/user/form.html", "/user/form.html"),
    USER_SIGNUP("/user/signup", "/user/signup"),
    STYLE_CSS("/css/styles.css", "/css/styles.css"),
    SCRIPTS_JS("/js/scripts.js", "/js/scripts.js"),
    FAVICON("/favicon.ico", "/favicon.ico"),
    QNA_SHOW("/qna/show.html", "/qna/show.html"),
    QNA_FORM("/qna/form.html", "/qna/form.html");

    private String path;
    private String html;

    Url(String path, String html) {
        this.path = path;
        this.html = html;
    }

    public static Url of(String path) {
        for (Url url : values()) {
            if (url.path.equals(path)) {
                return url;
            }
        }
        return null;
    }

    public String getPath() {
        return path;
    }

    public String getHtml() {
        return html;
    }

    public String getContentType() {
        if (path.endsWith(".css"))
            return "text/css";
        if (path.endsWith(".js"))
            return "application/javascript";
        if (path.endsWith(".png"))
            return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg"))
            return "image/jpeg";

        return "text/html;charset=utf-8";
    }
}
