package webserver;

import webserver.Controller;
import http.HttpRequest;
import http.HttpResponse;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class RequestMapper {

    private final HttpRequest request;
    private final HttpResponse response;

    private final Map<String, Controller> controllers = new HashMap<>();

    public RequestMapper(HttpRequest request, HttpResponse response) {
        this.request = request;
        this.response = response;

        // URL 매핑
        controllers.put("POST:/user/signup", new SignupController());
        controllers.put("POST:/user/login", new LoginController());
        controllers.put("GET:/user/userList", new UserListController());
        controllers.put("GET:/", new HomeController());
    }

    public void proceed() {
        String method = request.getMethod();
        String url = request.getUrl();

        // "/" → index.html 처리
        if (url.equals("/")) {
            url = "/index.html";
        }

        String key = method + ":" + url;
        Controller controller = controllers.get(key);

        try {
            // 1. 컨트롤러 있으면 실행
            if (controller != null) {
                controller.execute(request, response);
                return;
            }

            // 2. static 파일 처리
            File file = new File("./webapp" + url);

            if (file.exists()) {
                response.forward(url);
            } else {
                response.notFound(); // ← 이거 없으면 아래 코드 써도 됨
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}