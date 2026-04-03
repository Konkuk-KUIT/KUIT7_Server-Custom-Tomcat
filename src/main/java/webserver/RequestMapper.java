package webserver;

import controller.*;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpMethod;
import http.util.UrlPath;

import java.util.HashMap;
import java.util.Map;

public class RequestMapper {
    private final HttpRequest request;
    private final HttpResponse response;
    private final Map<String, Controller> controllers = new HashMap<>();

    public RequestMapper(HttpRequest request, HttpResponse response) {
        this.request = request;
        this.response = response;

        controllers.put(UrlPath.ROOT.path(), new HomeController());
        controllers.put(UrlPath.USER_SIGNUP.path(), new SignUpController());
        controllers.put(UrlPath.USER_LOGIN.path(), new LoginController());
        controllers.put(UrlPath.USER_LIST.path(), new ListController());
    }

    public void proceed() throws Exception {
        Controller controller = findController();
        controller.execute(request, response);
    }

    private Controller findController() {
        String method = request.getMethod();
        String url = request.getUrl();

        if (HttpMethod.GET.name().equals(method) && url.startsWith(UrlPath.USER_SIGNUP.path() + "?")) {
            return new SignUpController();
        }

        if (url.endsWith(".html") || url.endsWith(".css")) {
            return new ForwardController();
        }

        Controller controller = controllers.get(url);
        if (controller != null) {
            return controller;
        }

        return new ForwardController();
    }
}