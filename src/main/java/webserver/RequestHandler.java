package webserver;

import db.MemoryUserRepository;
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

    public RequestHandler(Socket connection) {
        this.connection = connection;
    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! Connected IP : " + connection.getInetAddress() + ", Port : " + connection.getPort());
        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            DataOutputStream dos = new DataOutputStream(out);

            String requestLine = br.readLine();
            String[] tokens = requestLine.split(" ");

            String requestMethod = tokens[0];
            String requestPath = tokens[1];

            // 요구사항 2: GET 방식으로 회원가입하기
            if (requestPath.contains("signup") && requestMethod.equalsIgnoreCase("GET")) {
                User user = parseUser(requestPath);
                MemoryUserRepository.getInstance().addUser(user);
                response302Header(dos, "/index.html", null);
            }

            // 요구사항 3: POST 방식으로 회원가입하기
            if (requestPath.contains("signup") && requestMethod.equalsIgnoreCase("POST")) {
                int requestContentLength = 0;
                while (true) {
                    final String line = br.readLine();
                    if (line.equals("")) {
                        break;
                    }
                    // header info
                    if (line.startsWith("Content-Length")) {
                        requestContentLength = Integer.parseInt(line.split(": ")[1]);
                    }
                }

                // Body 읽어오기
                if (requestContentLength > 0) {
                    String body = IOUtils.readData(br, requestContentLength);

                    User test = parseUser(body);
                    MemoryUserRepository.getInstance().addUser(test);
                    response302Header(dos, "/index.html", null);
                }
            }

            // 요구사항 5: 로그인 하기
            if (requestPath.contains("login")) {
                int requestContentLength = 0;
                while (true) {
                    final String line = br.readLine();
                    if (line.equals("")) {
                        break;
                    }
                    // header info
                    if (line.startsWith("Content-Length")) {
                        requestContentLength = Integer.parseInt(line.split(": ")[1]);
                    }
                }

                // Body 읽어오기
                if (requestContentLength > 0) {
                    String body = IOUtils.readData(br, requestContentLength);
                    User requestUser = parseUser(body);
                    User repositoryUser = MemoryUserRepository.getInstance().findUserById(requestUser.getUserId());

                    if (repositoryUser != null && repositoryUser.getPassword().equals(requestUser.getPassword())) {
                        response302Header(dos, "/index.html", "logined=true");  // 쿠키 설정과 함께 302Header
                        return;
                    }
                    response302Header(dos, "/user/login_failed.html", null);
                }
            }

            // 요구사항 6: 사용자 목록 출력
            if (requestPath.contains("userList")) {
                Map<String, String> headers = new HashMap<>();
                String line;
                while (!(line = br.readLine()).equals("")) {
                    String[] headerTokens = line.split(": ");
                    headers.put(headerTokens[0], headerTokens[1]);
                }
                String cookie = headers.get("Cookie");
                System.out.println(cookie);
                if (cookie == null || !cookie.contains("logined=true")) {
                    response302Header(dos, "/user/login.html", null);
                }
                response302Header(dos, "/user/list.html", null);
            }

            // 요구사항 1, 7: HTML 및 CSS 출력
            if (requestMethod.equals("GET")) {
                if (requestPath.equals("/")) requestPath = "/index.html";

                File file = new File("webapp" + requestPath);
                byte[] body = Files.readAllBytes(file.toPath());
                response200Header(dos, body.length, "text/html");
                responseBody(dos, body);
            }

        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response200Header(DataOutputStream dos, int lengthOfBodyContent, String contentType) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            dos.writeBytes("Content-Type: " + contentType + ";charset=utf-8\r\n");
            dos.writeBytes("Content-Length: " + lengthOfBodyContent + "\r\n");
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

    // 요구사항 4: 302 status code 적용
    private void response302Header(DataOutputStream dos, String path, String cookieValue) {
        try {
            dos.writeBytes("HTTP/1.1 302 Found \r\n");
            dos.writeBytes("Location: " + path + "\r\n");
            if (cookieValue != null) {
                dos.writeBytes("Set-Cookie: " + cookieValue + "\r\n");
            }
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    // 주어진 요청으로부터 유저 객체 파싱 함수
    private User parseUser(String path) {
        Map<String, String> map = HttpRequestUtils.parseQueryParameter(path);
        return new User(
                map.get("userId"),
                map.get("password"),
                map.get("name"),
                map.get("email")
        );
    }
}