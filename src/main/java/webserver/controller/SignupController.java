package webserver.controller;

import db.MemoryUserRepository;
import model.User;
import webserver.http.HttpRequest;
import webserver.http.HttpResponse;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

public class SignupController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws IOException{
        Map<String, String> params = parseParams(request);

        // 회원 가입
        User user = new User(
                params.get("userId"),
                params.get("password"),
                params.get("name"),
                params.get("email")
        );
        MemoryUserRepository.getInstance().addUser(user);

        response.redirect("/index.html");
    }

    private Map<String, String> parseParams(HttpRequest request) throws IOException {
        String data = request.getBody();
        //body가 없는 경우 queryString에서 가져오기(Url에 뒤에 붙은 데이터)
        if (data == null) data = request.getQueryString();

        Map<String, String> params = new HashMap<String, String>();

        //body나 queryString이 없는 경우 빈 맵 반환
        if(data == null) return params;

        for(String pair : data.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                params.put(URLDecoder.decode(kv[0], "UTF-8"),
                           URLDecoder.decode(kv[1], "UTF-8"));
            }
        }
        return params;
    }
}
