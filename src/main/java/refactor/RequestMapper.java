package refactor;

import controller.HomeController;
import controller.ListController;
import controller.LoginController;
import controller.SignupController;
import controller.Controller;

import java.util.HashMap;
import java.util.Map;

public class RequestMapper {

    private Map<String, Controller> controllers = new HashMap<>();

    public RequestMapper() {
        controllers.put("/", new HomeController());
        controllers.put("/index.html", new HomeController());
        controllers.put("/user/login", new LoginController());
        controllers.put("/user/signup", new SignupController());
        controllers.put("/user/userList", new ListController());
    }
    public Controller getController(String path) {
        return controllers.get(path);
    }

}
