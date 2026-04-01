package controller;

import db.MemoryUserRepository;
import http.util.HttpRequestUtils;
import model.User;
import http.HttpRequest;
import http.HttpResponse;

import java.util.Map;

public class SignUpController implements Controller{


    @Override
    public void execute(HttpRequest httpRequest, HttpResponse httpResponse) {

        String method = httpRequest.getMethod();


        if (method.equals("POST")){
            String body = httpRequest.getBody();
            Map<String, String> userMap = HttpRequestUtils.parseQueryParameter(body);
            User user = new User(userMap.get("userId"), userMap.get("password"), userMap.get("name"), userMap.get("email"));

            MemoryUserRepository repository = MemoryUserRepository.getInstance();
            repository.addUser(user);

            if (repository.findUserById(userMap.get("userId")) != null){
                httpResponse.redirect("/index.html");
            }
        }
        else if (method.equals("GET")) {
            String URI = httpRequest.getPath();
            String[] splitURI = URI.split("\\?"); // ? 파싱, 안하면 ID에 Null 들어감

            Map<String, String> userMap = HttpRequestUtils.parseQueryParameter(splitURI[1]);
            User user = new User(userMap.get("userId"), userMap.get("password"), userMap.get("name"), userMap.get("email"));

            MemoryUserRepository repository = MemoryUserRepository.getInstance();
            repository.addUser(user);

            if (repository.findUserById(userMap.get("userId")) != null){
                httpResponse.redirect("/index.html");
            }

        }

    }
}
