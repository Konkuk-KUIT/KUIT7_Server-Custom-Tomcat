package webserver;

import db.MemoryUserRepository;
import http.HttpRequest;
import http.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;

import java.util.Map;

public class LoginController implements Controller {

    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        try {
            String body = request.getBody();

            Map<String, String> params =
                    HttpRequestUtils.parseQueryParameter(body);

            String userId = params.get("userId");
            String password = params.get("password");

            User user = MemoryUserRepository.getInstance().findUserById(userId);

            if (user != null && user.getPassword().equals(password)) {
                response.redirectWithCookie("/index.html");
            } else {
                response.redirect("/user/login_failed.html");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
