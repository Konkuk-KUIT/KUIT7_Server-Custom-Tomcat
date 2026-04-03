package webserver;

import db.MemoryUserRepository;
import http.*;
import http.util.HttpRequestUtils;
import http.util.IOUtils;
import model.User;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestHandler implements Runnable {
    Socket connection;
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());

    private final Map<String, Controller> controllers = new HashMap<>();

    public RequestHandler(Socket connection) {
        this.connection = connection;

        controllers.put("POST:/user/signup", new SignupController());
        controllers.put("POST:/user/login", new LoginController());
        controllers.put("GET:/user/userList", new UserListController());
    }

    @Override
    public void run() {

        log.log(Level.INFO, "New Client Connect! Connected IP : " + connection.getInetAddress() + ", Port : " + connection.getPort());
        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            DataOutputStream dos = new DataOutputStream(out);

            HttpRequest request = HttpRequest.from(br);
            HttpResponse response = new HttpResponse(dos);

            String method = request.getMethod();
            String url = request.getUrl();


            //index 처리
            if (url.equals("/")) {
                url = "/index.html";
            }

            String key = method + ":" + url;
            Controller controller = controllers.get(key);

            if (controller != null) {
                controller.execute(request, response);
                return;
            }

            File file = new File("./webapp" + url);

            if (file.exists()) {
                response.forward(url);
            } else {
                response.notFound();
            }

        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

}