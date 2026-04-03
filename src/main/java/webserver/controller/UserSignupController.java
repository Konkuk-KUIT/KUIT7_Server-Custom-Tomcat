package webserver.controller;

import db.MemoryUserRepository;
import http.message.HttpRequest;
import http.message.HttpResponse;
import http.util.HttpRequestUtils;
import java.io.IOException;
import java.util.Map;
import model.User;
import model.constant.UserQueryKey;

public class UserSignupController implements Controller {
  @Override
  public void execute(HttpRequest httpRequest, HttpResponse httpResponse) throws IOException {
    String body = httpRequest.getBody();
    Map<String, String> params = HttpRequestUtils.parseQueryParameter(body);

    User user = new User(
      params.get(UserQueryKey.USER_ID.getValue()),
      params.get(UserQueryKey.PASSWORD.getValue()),
      params.get(UserQueryKey.NAME.getValue()),
      params.get(UserQueryKey.EMAIL.getValue())
    );
    MemoryUserRepository.getInstance().addUser(user);

    httpResponse.redirect("/index.html");
  }
}
