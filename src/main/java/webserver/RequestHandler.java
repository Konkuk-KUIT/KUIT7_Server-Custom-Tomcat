package webserver;

import ENUM.ContentType;
import ENUM.HttpMethod;
import ENUM.HttpStatus;
import db.MemoryUserRepository;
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

            String line = br.readLine();
            if (line == null) return;

            String[] tokens = line.split(" ");
            String path = tokens[1];
            HttpMethod httpMethod = HttpMethod.from(tokens[0]);
            log.log(Level.INFO, Arrays.toString(tokens));

            String contentType = ContentType.fromPath(path);


            if (path.equals("/")) {
                path = "/index.html";
            } else if (path.equals("/user/signup")) {
                int contentLength = 0;
                while (!line.equals("")) {
                    line = br.readLine();
                    if (line.startsWith("Content-Length")) {
                        contentLength = Integer.parseInt(line.split(": ")[1]);
                    }
                }
                Map<String, String> params = null;
                if (contentLength > 0) {
                    String queryString = IOUtils.readData(br, contentLength);
                    params = HttpRequestUtils.parseQueryParameter(queryString);
                    User user = new User(params.get("userId"), params.get("password"), params.get("name"), params.get("email"));
                    MemoryUserRepository.getInstance().addUser(user);

                    response302Header(dos, "/index.html");
                }

                path = "/index.html";

                log.log(Level.INFO, "회원가입완료", params.get("name"));
            } else if (path.equals("/user/login")) {
                int contentLength = 0;
                while (!line.equals("")) {
                    line = br.readLine();
                    if (line.startsWith("Content-Length")) {
                        contentLength = Integer.parseInt(line.split(": ")[1]);
                    }
                }
                Map<String, String> params = null;
                if (contentLength > 0) {
                    String queryString = IOUtils.readData(br, contentLength);
                    params = HttpRequestUtils.parseQueryParameter(queryString);
                    String userId = params.get("userId");
                    String password = params.get("password");
                    User user = MemoryUserRepository.getInstance().findUserById(userId);

                    if (user != null && user.getPassword().equals(password)) {
                        // [성공] 아이디가 존재하고, 그 유저의 비밀번호가 입력한 비밀번호와 일치할 때
                        log.log(Level.INFO, "로그인 성공: " + userId);
                        response302HeaderWithCookie(dos, "/index.html", "logined=true; Path=/");
                    } else {
                        // [실패] 유저가 없거나(null), 비밀번호가 틀렸을 때
                        log.log(Level.INFO, "로그인 실패: " + userId);
                        response302Header(dos, "/user/login_failed.html");
                    }
                }
            }else if (path.equals("/user/userList")) {
                boolean isLogined = false;
                while (!line.equals("")) {
                    line = br.readLine();
                    if (line.startsWith("Cookie")) {
                        if (line.contains("logined=true")) {
                            isLogined = true;
                        }
                    }
                }
                if (isLogined) {
                    response302Header(dos, "/user/list.html");
                } else  {
                    response302Header(dos, "/index.html");
                }
            }


            File file = new File("./webapp" + path);
            if (file.exists()) {

                byte[] body = Files.readAllBytes(file.toPath());
                response200Header(dos, body.length, contentType);
                responseBody(dos, body);

            } else {
                byte[] body = "404 Not Found".getBytes();
                responseBody(dos, body);
            }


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
            dos.writeBytes("Set-Cookie: " + cookie + " \r\n"); // 예: logined=true; Path=/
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

}