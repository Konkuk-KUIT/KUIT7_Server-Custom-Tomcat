package Controller;

import db.MemoryUserRepository;
import http.util.HttpRequest;
import http.util.HttpResponse;
import model.User;

public class CreateUserController implements Controller {
    @Override
    public void service(HttpRequest request, HttpResponse response) {
        User user = new User(
                request.getParameter("userId"),
                request.getParameter("password"),
                request.getParameter("name"),
                request.getParameter("email")
        );
        MemoryUserRepository.getInstance().addUser(user);
        response.sendRedirect("/index.html");
    }
}
