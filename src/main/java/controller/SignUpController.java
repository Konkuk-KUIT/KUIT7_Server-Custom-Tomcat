package controller;

import db.MemoryUserRepository;
import http.request.HttpRequest;
import http.response.HttpResponse;
import model.User;

import java.util.Map;

public class SignUpController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        Map<String, String> params;
        if (request.getMethod().equalsIgnoreCase("GET")) {
            int idx = request.getUrl().indexOf('?');
            params = idx != -1 ? http.util.HttpRequestUtils.parseQueryParameter(request.getUrl().substring(idx + 1)) : Map.of();
        } else {
            params = http.util.HttpRequestUtils.parseQueryParameter(request.getBody());
        }
        if (!params.isEmpty()) {
            User user = new User(
                params.getOrDefault("userId", ""),
                params.getOrDefault("password", ""),
                params.getOrDefault("name", ""),
                params.getOrDefault("email", "")
            );
            MemoryUserRepository.getInstance().addUser(user);
        }
        response.redirect("/index.html");
    }
}
