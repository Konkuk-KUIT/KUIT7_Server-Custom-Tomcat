package ENUM;

public enum ContentType {
    HTML("text/html"),
    CSS("text/css"),
    JS("application/javascript"),
    PNG("image/png");

    private final String value;

    ContentType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    // 파일 경로(path)를 받아서 알맞은 ContentType을 찾아주는 유틸리티 메서드
    public static String fromPath(String path) {
        if (path.endsWith(".css")) return CSS.getValue();
        if (path.endsWith(".js")) return JS.getValue();
        if (path.endsWith(".png")) return PNG.getValue();
        return HTML.getValue(); // 기본값
    }
}
