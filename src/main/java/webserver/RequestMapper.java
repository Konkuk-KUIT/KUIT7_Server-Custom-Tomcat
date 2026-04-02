package webserver;

import Controller.*;
import http.HttpRequest;
import http.HttpResponse;
import http.Url;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class RequestMapper {

    Map<String, Controller> controllers = new HashMap<>();
    HttpRequest request;
    HttpResponse response;

    public RequestMapper(HttpRequest request, HttpResponse response) {
        this.request = request;
        this.response = response;
        controllers.put(Url.INDEX.getPath(), new ForwardController());
        controllers.put(Url.DEFAULT.getPath(), new HomeController());
        controllers.put(Url.LOGIN_FORM.getPath(), new LoginController());
        controllers.put(Url.USER_SIGNUP.getPath(), new SignUpController());
        controllers.put(Url.USER_LIST.getPath(), new ListController());
    }

    public void proceed() {
        try {
            Controller controller = controllers.get(request.getUrl());
            if (controller == null) {
                controller = new ForwardController();
            }
            controller.execute(request, response);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
