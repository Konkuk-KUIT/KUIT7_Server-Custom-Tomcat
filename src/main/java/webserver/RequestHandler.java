package webserver;

import db.MemoryUserRepository;
import http.util.HttpRequestUtils;
import model.User;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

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

            // 1. 요청의 첫 번째 줄(Request Line) 읽기
            String line = br.readLine();
            if (line == null) {
                return;
            }
            log.log(Level.INFO, "Request Line : " + line);

            // 2. 공백을 기준으로 쪼개서 URL 부분만 추출 (예: "GET /index.html HTTP/1.1" -> "/index.html")
            String[] tokens = line.split(" ");
            String method = tokens[0];
            String url = tokens[1];


            int contentLength = 0;
            boolean isLogined = false;

            while (!line.isEmpty()) { // 빈 줄(Empty Line)이 나올 때까지 헤더를 읽음
                line = br.readLine();
                log.log(Level.INFO, "Header : " + line);

                if (line.contains("Content-Length")) {
                    String[] headerTokens = line.split(":");
                    contentLength = Integer.parseInt(headerTokens[1].trim());
                }

                if (line.contains("Cookie") && line.contains("logined=true")){
                    isLogined = true;
                }
            }

            if (method.equals("POST") && url.equals("/user/signup")) {
                String body = http.util.IOUtils.readData(br, contentLength);
                log.log(Level.INFO, "Request Body : " + body);

                // 2. HttpRequestUtils를 이용해 쿼리스트링을 Map 형태로 파싱
                Map<String, String> params = HttpRequestUtils.parseQueryParameter(body);

                // 3. User 모델 객체 생성
                User user = new User(
                        params.get("userId"),
                        params.get("password"),
                        params.get("name"),
                        params.get("email")
                );

                db.MemoryUserRepository.getInstance().addUser(user);
                log.log(Level.INFO, "회원가입 성공! User 정보 : " + user.toString());

                // 5. 회원가입 완료 후 index.html로 리다이렉트 (302 응답)
                response302Header(dos, "/index.html");
                return; // 로직 종료 (아래 정적 파일 처리로 넘어가지 않게 함)
            }

            if (method.equals("POST") && url.equals("/user/login")) {
                // 1. Request Body 읽기 (아이디, 비밀번호 추출)
                String body = http.util.IOUtils.readData(br, contentLength);
                Map<String, String> params = http.util.HttpRequestUtils.parseQueryParameter(body);

                String userId = params.get("userId");
                String password = params.get("password");

                // 2. Repository에서 유저 찾기 (메서드명은 MemoryUserRepository 확인 후 맞춰주세요)
                User user = db.MemoryUserRepository.getInstance().findUserById(userId);

                // 3. 유저가 존재하고 비밀번호가 일치하는지 확인
                if (user != null && user.getPassword().equals(password)) {
                    log.log(Level.INFO, "로그인 성공! : " + userId);
                    // 성공 시 쿠키를 포함하여 index.html로 리다이렉트
                    response302HeaderWithCookie(dos, "/index.html", "logined=true");
                } else {
                    log.log(Level.INFO, "로그인 실패! : " + userId);
                    // 실패 시 login_failed.html로 리다이렉트 (경로는 프로젝트 구조에 맞게 수정)
                    response302Header(dos, "/user/login_failed.html");
                }
                return; // 로직 종료
            }

            if (url.equals("/user/userList")){
                if (!isLogined) {
                    log.log(Level.INFO, "접근 권한 없음! 로그인 페이지로 이동합니다.");
                    response302Header(dos, "/user/login.html");
                    return;
                }

                url = "/user/list.html";
            }

            // 3. 기본 경로("/")로 접속하면 "/index.html"로 연결되도록 처리
            if (url.equals("/")) {
                url = "/index.html";
            }

            File file = new File("./webapp" + url);

            if (!file.exists()) {
                log.log(Level.WARNING, "File Not Found : " + url);
                // 없는 파일이면 아무 작업도 하지 않고 스레드 종료 (또는 404 응답을 보낼 수도 있습니다)
                return;
            }
            String contentType = "text/html;charset=utf-8";

            if (url.endsWith(".css")) {
                contentType = "text/css;charset=utf-8"; // css 파일일 경우 변경
            } else if (url.endsWith(".js")) {
                contentType = "application/javascript;charset=utf-8"; // 내친김에 js 확장자도 추가!
            }

            byte[] body = Files.readAllBytes(file.toPath());
            response200Header(dos, body.length, contentType);
            responseBody(dos, body);

        } catch (IOException e) {
            log.log(Level.SEVERE,e.getMessage());
        }
    }

    private void response302Header(DataOutputStream dos, String redirectUrl) {
        try {
            dos.writeBytes("HTTP/1.1 302 Found \r\n");
            dos.writeBytes("Location: " + redirectUrl + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }
    private void response302HeaderWithCookie(DataOutputStream dos, String redirectUrl, String cookie) {
        try {
            dos.writeBytes("HTTP/1.1 302 Found \r\n");
            dos.writeBytes("Location: " + redirectUrl + "\r\n");
            dos.writeBytes("Set-Cookie: " + cookie + " \r\n"); // 핵심: 쿠키를 헤더에 추가!
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response200Header(DataOutputStream dos, int lengthOfBodyContent, String contentType) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            dos.writeBytes("Content-Type: " + contentType + "\r\n");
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

}