package webserver;

import java.io.*;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;
import http.message.HttpRequest;
import http.message.HttpResponse;
import webserver.controller.Controller;
import webserver.controller.ForwardController;
import webserver.controller.HomeController;
import webserver.controller.UserLoginController;
import webserver.controller.UserListController;
import webserver.controller.UserSignupController;

public class RequestHandler implements Runnable{
    Socket connection;
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());

    public RequestHandler(Socket connection) {
        this.connection = connection;
    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! Connected IP : " + connection.getInetAddress() + ", Port : " + connection.getPort());
        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()){
            BufferedReader br = new BufferedReader(new InputStreamReader(in));

            // HTTP 요청 파싱
            HttpRequest httpRequest = HttpRequest.from(br);
            HttpResponse httpResponse = new HttpResponse(out);

            // "/" 를 "/index.html" 로 변환
            String url = httpRequest.getUrl();
            if (url.equals("/")) {
                url = "/index.html";
            }

            // URL별 Controller 선택
            Controller controller = new ForwardController();

            if (url.equals("/")) {
                controller = new HomeController();
            }
            if (url.equals("/user/signup")) {
                controller = new UserSignupController();
            }
            if (url.equals("/user/login")) {
                controller = new UserLoginController();
            }
            if (url.equals("/user/userList")) {
                controller = new UserListController();
            }

            controller.execute(httpRequest, httpResponse);

        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

}