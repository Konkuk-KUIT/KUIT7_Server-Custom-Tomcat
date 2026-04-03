package webserver.controller;

import db.MemoryUserRepository;
import http.constant.HttpHeader;
import http.message.HttpRequest;
import http.message.HttpResponse;
import http.util.HttpRequestUtils;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import model.User;
import model.constant.UserQueryKey;

public class UserLoginController implements Controller {
  @Override
  public void execute(HttpRequest httpRequest, HttpResponse httpResponse) throws IOException {
    String body = httpRequest.getBody();
    Map<String, String> params = HttpRequestUtils.parseQueryParameter(body);

    User loginUser = MemoryUserRepository.getInstance().findUserById(params.get(UserQueryKey.USER_ID.getValue()));

    if (loginUser != null && loginUser.getPassword().equals(params.get(UserQueryKey.PASSWORD.getValue()))) {
      redirectWithCookie(httpResponse);
    } else {
      httpResponse.redirect("/user/login_failed.html");
    }
  }

  private void redirectWithCookie(HttpResponse httpResponse) throws IOException {
    DataOutputStream dos = new DataOutputStream(httpResponse.getOutputStream());
    dos.writeBytes("HTTP/1.1 302 Found \r\n");
    dos.writeBytes(HttpHeader.LOCATION.getValue() + ": /index.html\r\n");
    dos.writeBytes(HttpHeader.SET_COOKIE.getValue() + ": logined=true\r\n");
    dos.writeBytes("\r\n");
    dos.flush();
  }
}
