package webserver;

import http.HttpRequest;
import http.HttpResponse;

public class UserListController implements Controller {

    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        try {
            String cookie = request.getHeaders().get("Cookie");

            boolean isLogin = cookie != null && cookie.contains("logined=true");

            if (isLogin) {
                response.forward("/user/list.html");
            } else {
                response.redirect("/user/login.html");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
