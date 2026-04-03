package webserver;

import http.message.HttpRequest;
import http.message.HttpResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import webserver.controller.Controller;
import webserver.controller.ForwardController;
import webserver.controller.HomeController;
import webserver.controller.UserLoginController;
import webserver.controller.UserListController;
import webserver.controller.UserSignupController;

public class RequestMapper {
  private HttpRequest httpRequest;
  private HttpResponse httpResponse;
  private Map<String, Controller> controllers;

  public RequestMapper(HttpRequest httpRequest, HttpResponse httpResponse) {
    this.httpRequest = httpRequest;
    this.httpResponse = httpResponse;
    this.controllers = new HashMap<>();
    initializeControllers();
  }

  private void initializeControllers() {
    controllers.put("/", new HomeController());
    controllers.put("/user/signup", new UserSignupController());
    controllers.put("/user/login", new UserLoginController());
    controllers.put("/user/userList", new UserListController());
  }

  public void proceed() throws IOException {
    String url = httpRequest.getUrl();

    Controller controller = controllers.getOrDefault(url, new ForwardController());
    controller.execute(httpRequest, httpResponse);
  }
}
