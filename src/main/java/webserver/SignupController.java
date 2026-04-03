package webserver;

import db.MemoryUserRepository;
import http.HttpRequest;
import http.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;

import java.util.Map;

public class SignupController implements Controller {

    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        try {
            String body = request.getBody();

            Map<String, String> params =
                    HttpRequestUtils.parseQueryParameter(body);

            User user = new User(
                    params.get("userId"),
                    params.get("password"),
                    params.get("name"),
                    params.get("email")
            );

            MemoryUserRepository.getInstance().addUser(user);

            response.redirect("/index.html");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
