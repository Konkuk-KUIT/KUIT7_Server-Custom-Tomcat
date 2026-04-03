package webserver;

import ENUM.ContentType;
import ENUM.HttpMethod;
import ENUM.HttpStatus;
import db.MemoryUserRepository;
import http.util.HttpRequest;
import http.util.HttpRequestUtils;
import http.util.HttpResponse;
import http.util.IOUtils;
import model.User;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static java.lang.Boolean.parseBoolean;

public class RequestHandler implements Runnable{
    Socket connection;
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());

    public RequestHandler(Socket connection) {
        this.connection = connection;
    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! Connected IP : " + connection.getInetAddress() + ", Port : " + connection.getPort());
        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            DataOutputStream dos = new DataOutputStream(out);


            HttpRequest request = HttpRequest.from(br);
            if (request == null) return;
            HttpResponse response = new HttpResponse(out);

            String path = request.getPath();
            log.log(Level.INFO, "Request Path : " + path);


            if (path.equals("/user/signup")) {
                // 회원가입 로직
                User user = new User(
                        request.getParameter("userId"),
                        request.getParameter("password"),
                        request.getParameter("name"),
                        request.getParameter("email")
                );
                MemoryUserRepository.getInstance().addUser(user);
                log.log(Level.INFO, "회원가입 완료: " + user.getName());
                response.sendRedirect("/index.html");

            } else if (path.equals("/user/login")) {
                // 로그인 로직
                User user = MemoryUserRepository.getInstance().findUserById(request.getParameter("userId"));
                if (user != null && user.getPassword().equals(request.getParameter("password"))) {
                    log.log(Level.INFO, "로그인 성공: " + user.getUserId());
                    response.addHeader("Set-Cookie", "logined=true; Path=/");
                    response.sendRedirect("/index.html");
                } else {
                    log.log(Level.INFO, "로그인 실패");
                    response.sendRedirect("/user/login_failed.html");
                }

            } else if (path.equals("/user/userList")) {
                if (isLogined((String) request.getHeader("Cookie"))) {
                    response.forward("/user/list.html");
                } else {
                    response.sendRedirect("/index.html");
                }
            }else {
                response.forward(path);
            }


            response.process();


        } catch (IOException e) {
            log.log(Level.SEVERE,e.getMessage());
        }
    }

    private void responseBody(DataOutputStream dos, byte[] body) {
        try {
            dos.write(body, 0, body.length);
            dos.flush();
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private String getDefaultPath(String path) {
        if (path.equals("/")) return "/index.html";
        return path;
    }

    private boolean isLogined(String cookieHeader) {
        return cookieHeader != null && cookieHeader.contains("logined=true");
    }

}