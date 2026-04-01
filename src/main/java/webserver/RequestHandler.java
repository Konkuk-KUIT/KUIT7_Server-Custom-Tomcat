package webserver;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import db.MemoryUserRepository;
import http.util.HttpRequestUtils;
import model.User;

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

            // URL 추출
            String url = requestLine.split(" ")[1];

            // URL을 경로와 쿼리스트링으로 분리
            String[] urlParts = url.split("\\?");
            String path = urlParts[0];

            // "/" 를 "/index.html" 로 변환
            if (path.equals("/")) {
                path = "/index.html";
            }

            // /user/signup 요청 처리 (회원가입)
            if (path.equals("/user/signup")) {
                // 쿼리스트링 파싱
                Map<String, String> params = HttpRequestUtils.parseQueryParameter(urlParts[1]);

                // User 생성 및 저장
                User user = new User(
                    params.get("userId"),
                    params.get("password"),
                    params.get("name"),
                    params.get("email")
                );
                MemoryUserRepository.getInstance().addUser(user);

                // 302 redirect
                response302Header(dos, "/index.html");
            } else {
                // 파일 서빙
                byte[] body = Files.readAllBytes(Paths.get("./webapp" + path));
                response200Header(dos, body.length);
                responseBody(dos, body);
            }

        } catch (IOException e) {
            log.log(Level.SEVERE,e.getMessage());
        }
    }

    private void response200Header(DataOutputStream dos, int lengthOfBodyContent) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            dos.writeBytes("Content-Type: text/html;charset=utf-8\r\n");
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

    private void response302Header(DataOutputStream dos, String path) {
        try {
            dos.writeBytes("HTTP/1.1 302 Found \r\n");
            dos.writeBytes("Location: " + path + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

}