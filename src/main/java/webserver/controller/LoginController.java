package webserver.controller;

import db.MemoryUserRepository;
import model.User;
import webserver.http.HttpRequest;
import webserver.http.HttpResponse;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class LoginController implements Controller{

    @Override
    public void execute(HttpRequest request, HttpResponse response) throws IOException{
        Map<String, String> params = parseParams(request);

        String userId = params.get("userId");
        String password = params.get("password");
        User user = MemoryUserRepository.getInstance().findUserById(userId);

        if(user != null&& user.getPassword().equals(password)){
            response.redirectWithCookie("/index.html");
        } else {
            response.redirect("/user/login_failed.html");
        }
    }

    private Map<String, String> parseParams(HttpRequest request) throws IOException {
        String data = request.getBody();
        if (data == null) data = request.getQueryString();

        Map<String, String> params = new HashMap<>();

        if (data == null) return params;

        for (String pair : data.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                params.put(
                        URLDecoder.decode(kv[0], "UTF-8"),
                        URLDecoder.decode(kv[1], "UTF-8")
                );
            }
        }
        return params;
    }
}
