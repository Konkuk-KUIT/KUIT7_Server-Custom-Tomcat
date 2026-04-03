package webserver;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import db.MemoryUserRepository;
import http.constant.HttpHeader;
import http.constant.HttpStatusCode;
import http.util.HttpRequestUtils;
import http.util.IOUtils;
import model.User;
import model.constant.UserQueryKey;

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
            DataOutputStream dos = new DataOutputStream(out);

            // HTTP 요청 라인 파싱
            String requestLine = br.readLine();
            if (requestLine == null) return;

            String[] requestParts = requestLine.split(" ");
            String path = requestParts[1];

            // 경로와 쿼리스트링 분리 (GET 요청에서만 필요)
            String[] pathParts = path.split("\\?");
            path = pathParts[0];

            // "/" 를 "/index.html" 로 변환
            if (path.equals("/")) {
                path = "/index.html";
            }

            // /user/signup 요청 처리 (회원가입)
            if (path.equals("/user/signup")) {
                // 헤더 읽기 및 Content-Length 추출
                int requestContentLength = 0;
                while (true) {
                    final String line = br.readLine();
                    if (line.equals("")) {
                        break;
                    }
                    if (line.startsWith(HttpHeader.CONTENT_LENGTH.getValue())) {
                        requestContentLength = Integer.parseInt(line.split(": ")[1]);
                    }
                }

                // body 읽기 및 파싱
                String body = IOUtils.readData(br, requestContentLength);
                Map<String, String> params = HttpRequestUtils.parseQueryParameter(body);

                // User 생성 및 저장
                User user = new User(
                    params.get(UserQueryKey.USER_ID.getValue()),
                    params.get(UserQueryKey.PASSWORD.getValue()),
                    params.get(UserQueryKey.NAME.getValue()),
                    params.get(UserQueryKey.EMAIL.getValue())
                );
                MemoryUserRepository.getInstance().addUser(user);

                // 302 redirect
                response302Header(dos, "/index.html");
            } else if (path.equals("/user/login")) {
                // 헤더 읽기 및 Content-Length 추출
                int requestContentLength = 0;
                while (true) {
                    final String line = br.readLine();
                    if (line.equals("")) {
                        break;
                    }
                    if (line.startsWith(HttpHeader.CONTENT_LENGTH.getValue())) {
                        requestContentLength = Integer.parseInt(line.split(": ")[1]);
                    }
                }

                // body 읽기 및 파싱
                String body = IOUtils.readData(br, requestContentLength);
                Map<String, String> params = HttpRequestUtils.parseQueryParameter(body);

                // repository에서 유저 조회
                User loginUser = MemoryUserRepository.getInstance().findUserById(params.get(UserQueryKey.USER_ID.getValue()));

                // 로그인 성공: 유저 존재 + 비밀번호 일치
                if (loginUser != null && loginUser.getPassword().equals(params.get(UserQueryKey.PASSWORD.getValue()))) {
                    response302HeaderWithCookie(dos, "/index.html");
                } else {
                    response302Header(dos, "/user/login_failed.html");
                }
            } else if (path.equals("/user/userList")) {
                // 헤더 읽기 및 Cookie 추출
                boolean isLogined = false;
                while (true) {
                    final String line = br.readLine();
                    if (line.equals("")) {
                        break;
                    }
                    if (line.startsWith(HttpHeader.COOKIE.getValue())) {
                        isLogined = line.contains("logined=true");
                    }
                }

                // 로그인 상태에 따라 분기
                if (isLogined) {
                    byte[] fileBody = Files.readAllBytes(Paths.get("./webapp/user/list.html"));
                    response200Header(dos, fileBody.length);
                    responseBody(dos, fileBody);
                } else {
                    response302Header(dos, "/user/login.html");
                }
            } else {
                // 파일 서빙
                byte[] fileBody = Files.readAllBytes(Paths.get("./webapp" + path));
                String contentType = "text/html;charset=utf-8";
                if (path.endsWith(".css")) {
                    contentType = "text/css";
                }
                response200Header(dos, fileBody.length, contentType);
                responseBody(dos, fileBody);
            }

        } catch (IOException e) {
            log.log(Level.SEVERE,e.getMessage());
        }
    }

    private void response200Header(DataOutputStream dos, int lengthOfBodyContent) {
        try {
            dos.writeBytes(HttpStatusCode.OK.getStatusLine() + "\r\n");
            dos.writeBytes(HttpHeader.CONTENT_TYPE.getValue() + ": text/html;charset=utf-8\r\n");
            dos.writeBytes(HttpHeader.CONTENT_LENGTH.getValue() + ": " + lengthOfBodyContent + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response200Header(DataOutputStream dos, int lengthOfBodyContent, String contentType) {
        try {
            dos.writeBytes(HttpStatusCode.OK.getStatusLine() + "\r\n");
            dos.writeBytes(HttpHeader.CONTENT_TYPE.getValue() + ": " + contentType + "\r\n");
            dos.writeBytes(HttpHeader.CONTENT_LENGTH.getValue() + ": " + lengthOfBodyContent + "\r\n");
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

    private void response302Header(DataOutputStream dos, String path) {
        try {
            dos.writeBytes(HttpStatusCode.FOUND.getStatusLine() + "\r\n");
            dos.writeBytes(HttpHeader.LOCATION.getValue() + ": " + path + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response302HeaderWithCookie(DataOutputStream dos, String path) {
        try {
            dos.writeBytes(HttpStatusCode.FOUND.getStatusLine() + "\r\n");
            dos.writeBytes(HttpHeader.LOCATION.getValue() + ": " + path + "\r\n");
            dos.writeBytes(HttpHeader.SET_COOKIE.getValue() + ": logined=true\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

}