package webserver;

import controller.*;
import http.request.HttpRequest;
import http.response.HttpResponse;

import java.util.HashMap;
import java.util.Map;

public class RequestMapper {
    private static final Map<String, Controller> controllers = new HashMap<>();
    static {
        controllers.put("/", new HomeController());
        controllers.put("/user/signup", new SignUpController());
        controllers.put("/user/login", new LoginController());
        controllers.put("/user/list.html", new ListController());
        // 정적 파일 등 기본 포워딩
        controllers.put("forward", new ForwardController());
    }

    private final HttpRequest request;
    private final HttpResponse response;

    public RequestMapper(HttpRequest request, HttpResponse response) {
        this.request = request;
        this.response = response;
    }

    public void proceed() throws Exception {
        String url = request.getUrl();
        Controller controller = controllers.get(url);
        if (controller == null) {
            // 정적 파일 등 기본 포워딩
            controller = controllers.get("forward");
        }
        controller.execute(request, response);
    }
}
