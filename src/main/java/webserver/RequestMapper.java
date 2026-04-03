package webserver;

import controller.*;
import http.request.HttpRequest;
import http.response.HttpResponse;

import java.util.HashMap;
import java.util.Map;

public class RequestMapper {

    private static final Map<String, Controller> CONTROLLERS = new HashMap<>();

    static {
        CONTROLLERS.put("/user/signup",   new SignUpController());
        CONTROLLERS.put("/user/login",    new LoginController());
        CONTROLLERS.put("/user/userList", new ListController());
    }

    private final HttpRequest  request;
    private final HttpResponse response;

    public RequestMapper(HttpRequest request, HttpResponse response) {
        this.request  = request;
        this.response = response;
    }

    public void proceed() throws Exception {
        Controller controller = CONTROLLERS.getOrDefault(
                request.getUrl(),
                new ForwardController()
        );
        controller.execute(request, response);
    }
}