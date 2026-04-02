package webserver;

import webserver.controller.*;
import webserver.http.HttpRequest;
import webserver.http.HttpResponse;

import java.util.HashMap;
import java.util.Map;

public class RequestMapper {
    private final HttpRequest request;
    private final HttpResponse response;

    private static final Map<String, Controller> controllers = new HashMap<>();

    static {
        controllers.put("/", new IndexController());
        controllers.put("/index.html", new IndexController());
        controllers.put("/user/signup", new SignupController());
        controllers.put("/user/login", new LoginController());
        controllers.put("/user/userList", new UserListController());
    }

    public RequestMapper(HttpRequest request, HttpResponse response) {
        this.request = request;
        this.response = response;
    }

    public void proceed() throws Exception {
        String path = request.getPath();

        Controller controller = controllers.get(path);

        if (controller == null) {
            response.forward(path); // 정적 파일
            return;
        }

        controller.execute(request, response);
    }
}
