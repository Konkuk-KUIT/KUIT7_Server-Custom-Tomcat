package webserver;

import controller.*;
import db.MemoryUserRepository;
import enums.HttpMethod;
import enums.HttpStatus;
import http.util.HttpRequest;
import http.util.HttpRequestUtils;
import http.util.HttpResponse;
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
    private Controller controller;

    public RequestHandler(Socket connection) {
        this.connection = connection;
    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! Connected IP : " + connection.getInetAddress() + ", Port : " + connection.getPort());
        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            DataOutputStream dos = new DataOutputStream(out);

            HttpResponse response = new HttpResponse(dos);
            HttpRequest request = HttpRequest.from(br);
            String requestPath = request.getPath();
            HttpMethod requestMethod = HttpMethod.parse(request.getMethod());

            if (requestMethod == HttpMethod.GET) {
                controller = new ForwardController();
            }

            if (requestPath.equals("/")) {
                controller = new HomeController();
            }

            if (requestPath.equals("/user/signup")) {
                controller = new SignUpController();
            }

            if (requestPath.equals("/user/login")) {
                controller = new LoginController();
            }

            if (requestPath.equals("/user/userList")) {
                controller = new UserListController();
            }
            controller.execute(request, response);

            /*

            // 요구사항 2: GET 방식으로 회원가입하기
            if (requestPath.contains("signup") && requestMethod == HttpMethod.GET) {
                User user = new User(request.getBody("userId"), request.getBody("password"),
                        request.getBody("name"), request.getBody("email"));
                MemoryUserRepository.getInstance().addUser(user);
                response.sendRedirect("/index.html");
            }

            // 요구사항 3: POST 방식으로 회원가입하기
            if (requestPath.contains("signup") && requestMethod == HttpMethod.POST) {
                User user = new User(request.getBody("userId"), request.getBody("password"),
                        request.getBody("name"), request.getBody("email"));
                MemoryUserRepository.getInstance().addUser(user);
                response.sendRedirect("/index.html");
            }

            // 요구사항 5: 로그인 하기
            if (requestPath.contains("login") && requestMethod == HttpMethod.POST) {
                User user = MemoryUserRepository.getInstance().findUserById(request.getBody("userId"));
                if(user != null && user.getPassword().equals(request.getBody("password"))) {
                    response.addHeader("Set-Cookie", "logined=true; Path=/");
                    response.sendRedirect("/index.html");
                } else {
                    response.sendRedirect("/user/login_failed.html");
                }
            }

            // 요구사항 6: 사용자 목록 출력
            if (requestPath.contains("userList")) {
                String cookie = request.getHeader("Cookie");
                if(cookie == null || !cookie.contains("logined=true")) {
                    response.sendRedirect("/user/login.html");
                    return;
                }
                response.sendRedirect("/user/list.html");
            }

            // 요구사항 1, 7: HTML 및 CSS 출력
            if (requestMethod == HttpMethod.GET) {
                if (requestPath.equals("/")) requestPath = "/index.html";
                response.forward(requestPath);
            }

             */

        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }
}