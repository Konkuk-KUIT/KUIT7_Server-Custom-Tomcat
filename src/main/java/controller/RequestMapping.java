package controller;

import java.util.HashMap;
import java.util.Map;

public class RequestMapping {
    private static final Map<String, Controller> controllers = new HashMap<>();

    static {
        controllers.put("/user/signup", new UserCreateController());
        controllers.put("/user/login", new UserLoginController());
        controllers.put("/user/userList", new UserListController());
    }

    public static Controller getController(String url) {
        return controllers.get(url);
    }
}