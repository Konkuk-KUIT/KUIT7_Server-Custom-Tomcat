package webserver;

import controller.*;
import db.Repository;
import http.HttpMethod;
import http.RoutePath;
import http.request.HttpRequest;
import http.response.HttpResponse;

import java.util.HashMap;
import java.util.Map;

public class RequestMapper {
    private final HttpRequest request;
    private final HttpResponse response;
    private final Map<String, Controller> controllers = new HashMap<>();
    private final Controller forwardController = new ForwardController();
    private final Controller notFoundController = new NotFoundController();

    public RequestMapper(HttpRequest request, HttpResponse response, Repository repository) {
        this.request = request;
        this.response = response;
        controllers.put(RoutePath.ROOT.value(), new HomeController());
        controllers.put(RoutePath.SIGNUP.value(), new SignUpController(repository));
        controllers.put(RoutePath.LOGIN.value(), new LoginController(repository));
        controllers.put(RoutePath.USER_LIST.value(), new ListController());
    }

    public void proceed() {
        Controller controller = controllers.get(request.getPath());
        if (controller != null) {
            controller.execute(request, response);
            return;
        }

        if (request.getMethod() == HttpMethod.GET && isStaticResource(request.getPath())) {
            forwardController.execute(request, response);
            return;
        }

        notFoundController.execute(request, response);
    }

    private boolean isStaticResource(String path) {
        return path.endsWith(".html") || path.endsWith(".css") || path.endsWith(".js");
    }
}
