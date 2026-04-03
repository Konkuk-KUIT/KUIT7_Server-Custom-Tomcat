package webserver.controller;

import http.constant.HttpHeader;
import http.message.HttpRequest;
import http.message.HttpResponse;
import java.io.IOException;
import java.util.Map;

public class UserListController implements Controller {
  @Override
  public void execute(HttpRequest httpRequest, HttpResponse httpResponse) throws IOException {
    Map<String, String> headers = httpRequest.getHttpHeaders();
    String cookieHeader = headers.get(HttpHeader.COOKIE.getValue());

    boolean isLogined = cookieHeader != null && cookieHeader.contains("logined=true");

    if (isLogined) {
      httpResponse.forward("/user/list.html");
    } else {
      httpResponse.redirect("/user/login.html");
    }
  }
}
