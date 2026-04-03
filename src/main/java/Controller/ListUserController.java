package Controller;

import http.util.HttpRequest;
import http.util.HttpResponse;

public class ListUserController implements Controller {
    @Override
    public void service(HttpRequest request, HttpResponse response) {
        if (isLogined((String) request.getHeader("Cookie"))) {
            response.forward("/user/list.html");
        } else {
            response.sendRedirect("/index.html");
        }
    }

    private boolean isLogined(String cookieHeader) {
        return cookieHeader != null && cookieHeader.contains("logined=true");
    }
}
