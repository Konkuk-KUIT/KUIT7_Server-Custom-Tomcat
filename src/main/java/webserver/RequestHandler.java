package webserver;

import ENUM.ContentType;
import ENUM.HttpMethod;
import ENUM.HttpStatus;
import db.MemoryUserRepository;
import http.util.HttpRequest;
import http.util.HttpRequestUtils;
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
                response302Header(dos, "/index.html");
                return;

            } else if (path.equals("/user/login")) {
                // 로그인 로직
                User user = MemoryUserRepository.getInstance().findUserById(request.getParameter("userId"));
                if (user != null && user.getPassword().equals(request.getParameter("password"))) {
                    log.log(Level.INFO, "로그인 성공: " + user.getUserId());
                    response302HeaderWithCookie(dos, "/index.html", "logined=true; Path=/");
                } else {
                    log.log(Level.INFO, "로그인 실패");
                    response302Header(dos, "/user/login_failed.html");
                }
                return;

            } else if (path.equals("/user/userList")) {
                // 사용자 목록 조회 권한 체크
                if (isLogined((String) request.getHeader("Cookie"))) {
                    path = "/user/list.html"; // 로그인 되었으면 리스트 페이지로 경로 변경
                } else {
                    response302Header(dos, "/user/login.html");
                    return;
                }
            }

            // 3. 정적 파일 응답 (index.html, css, js 등)
            byte[] body = Files.readAllBytes(new File("./webapp" + getDefaultPath(path)).toPath());
            response200Header(dos, body.length, ContentType.fromPath(path));
            responseBody(dos, body);


        } catch (IOException e) {
            log.log(Level.SEVERE,e.getMessage());
        }
    }

    private void response200Header(DataOutputStream dos, int lengthOfBodyContent, String contentType) {
        try {
            dos.writeBytes("HTTP/1.1 " + HttpStatus.OK.getCode() + " " + HttpStatus.OK.getMessage() + " \r\n");
            dos.writeBytes("Content-Type: " + contentType + ";charset=utf-8\r\n");
            dos.writeBytes("Content-Length: " + lengthOfBodyContent + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response302Header(DataOutputStream dos, String url) {
        try {
            dos.writeBytes("HTTP/1.1 " + HttpStatus.FOUND.getCode() + " " + HttpStatus.FOUND.getMessage() + " \r\n");
            dos.writeBytes("Location: " + url + " \r\n"); // 이동할 주소
            dos.writeBytes("\r\n"); // 헤더의 끝을 알리는 빈 줄
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response302HeaderWithCookie(DataOutputStream dos, String url, String cookie) {
        try {
            dos.writeBytes("HTTP/1.1 " + HttpStatus.FOUND.getCode() + " " + HttpStatus.FOUND.getMessage() + " \r\n");
            dos.writeBytes("Location: " + url + " \r\n");
            dos.writeBytes("Set-Cookie: " + cookie + " \r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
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