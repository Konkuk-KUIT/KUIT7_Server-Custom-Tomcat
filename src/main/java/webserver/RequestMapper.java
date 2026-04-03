package webserver;

import controller.*;
import http.request.HttpRequest;
import http.response.HttpResponse;

import java.util.Map;

public class RequestMapper {
    private static final Map<String, RequestController> controllerMap = Map.of(
            "/index.html", new HomeController(),
            "/", new HomeController(),
            "/user/signup", new SignUpController(),
            "/user/login", new LoginController(),
            "/user/userList", new ListController(),
            "/signup.html", new SignUpController()
    );

    private HttpRequest request;
    private HttpResponse response;

    public RequestMapper(HttpRequest httpRequest, HttpResponse httpResponse) {
            this.request = httpRequest;
            this.response = httpResponse;
    }

    public void proceed() throws Exception {
        String path = request.getPath();

        RequestController controller;

        if(path.equals("/")) path = "/index.html";

        if(path.endsWith(".css")) {
            new ForwardController().execute(request, response);
            return;
        }

        controller = controllerMap.get(path);

        if(controller == null) {
            controller = new ForwardController();
        }

        controller.execute(request, response);

    }
}
