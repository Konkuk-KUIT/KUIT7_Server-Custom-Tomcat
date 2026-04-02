package webserver;

import controller.*;
import http.request.HttpRequest;
import http.response.HttpResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class RequestMapper {
    // URL → Controller 매핑 (static으로 한 번만 초기화)
    private static final Map<String, Controller> controllers = new HashMap<>();

    static {
        controllers.put("/", new HomeController());
        controllers.put("/user/signup", new SignUpController());
        controllers.put("/user/login", new LoginController());
        controllers.put("/user/userList", new ListController());
    }

    private final HttpRequest httpRequest;
    private final HttpResponse httpResponse;

    public RequestMapper(HttpRequest httpRequest, HttpResponse httpResponse) {
        this.httpRequest = httpRequest;
        this.httpResponse = httpResponse;
    }

    public void proceed() throws IOException {
        String url = httpRequest.getUrl();
        // 매핑된 컨트롤러가 없으면 ForwardController로 파일 그대로 반환
        Controller controller = controllers.getOrDefault(url, new ForwardController());
        controller.execute(httpRequest, httpResponse);
    }
}