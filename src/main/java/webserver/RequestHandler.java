
package webserver;

import java.io.*;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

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

            // 첫 줄: HTTP 요청 라인 파싱
            String requestLine = br.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                return;
            }
            String[] tokens = requestLine.split(" ");
            String method = tokens[0];
            String url = tokens[1];

            // 헤더 파싱
            String cookieHeader = null;
            List<String> headerLines = new ArrayList<>();
            String headerLine;
            while ((headerLine = br.readLine()) != null && !headerLine.equals("")) {
                headerLines.add(headerLine);
                if (headerLine.startsWith("Cookie:")) {
                    cookieHeader = headerLine;
                }
            }

            // 회원가입 처리 (GET/POST)
            if (url.startsWith("/user/signup")) {
                Map<String, String> params = new HashMap<>();
                if (method.equals("GET")) {
                    int idx = url.indexOf('?');
                    if (idx != -1 && idx < url.length() - 1) {
                        String queryString = url.substring(idx + 1);
                        params = http.util.HttpRequestUtils.parseQueryParameter(queryString);
                    }
                } else if (method.equals("POST")) {
                    int contentLength = 0;
                    for (String h : headerLines) {
                        if (h.startsWith("Content-Length")) {
                            contentLength = Integer.parseInt(h.split(": ")[1]);
                        }
                    }
                    if (contentLength > 0) {
                        String body = http.util.IOUtils.readData(br, contentLength);
                        params = http.util.HttpRequestUtils.parseQueryParameter(body);
                    }
                }
                if (!params.isEmpty()) {
                    model.User user = new model.User(
                        params.getOrDefault("userId", ""),
                        params.getOrDefault("password", ""),
                        params.getOrDefault("name", ""),
                        params.getOrDefault("email", "")
                    );
                    db.MemoryUserRepository.getInstance().addUser(user);
                }
                response302Header(dos, "/index.html");
                return;
            }

            // 로그인 처리 (POST)
            if (url.startsWith("/user/login") && method.equals("POST")) {
                int contentLength = 0;
                for (String h : headerLines) {
                    if (h.startsWith("Content-Length")) {
                        contentLength = Integer.parseInt(h.split(": ")[1]);
                    }
                }
                Map<String, String> params = new HashMap<>();
                if (contentLength > 0) {
                    String body = http.util.IOUtils.readData(br, contentLength);
                    params = http.util.HttpRequestUtils.parseQueryParameter(body);
                }
                String userId = params.getOrDefault("userId", "");
                String password = params.getOrDefault("password", "");
                model.User user = db.MemoryUserRepository.getInstance().findUserById(userId);
                if (user != null && user.getPassword().equals(password)) {
                    response302HeaderWithCookie(dos, "/index.html", "logined=true");
                } else {
                    response302Header(dos, "/user/login_failed.html");
                }
                return;
            }

            // /user/list.html 접근 제어
            if (url.equals("/user/list.html")) {
                boolean logined = false;
                if (cookieHeader != null && cookieHeader.contains("logined=true")) {
                    logined = true;
                }
                if (logined) {
                    File file = new File("webapp/user/list.html");
                    if (file.exists()) {
                        byte[] body = readFileToBytes(file);
                        String contentType = getContentType(url);
                        response200Header(dos, body.length, contentType);
                        responseBody(dos, body);
                    } else {
                        byte[] body = "<h1>404 Not Found</h1>".getBytes();
                        response404Header(dos, body.length);
                        responseBody(dos, body);
                    }
                } else {
                    response302Header(dos, "/user/login.html");
                }
                return;
            }

            // / 또는 /index.html 요청 시
            if (url.equals("/") || url.equals("/index.html")) {
                url = "/index.html";
            }

            // webapp 폴더 내 파일 반환
            File file = new File("webapp" + url);
            if (file.exists() && !file.isDirectory()) {
                byte[] body = readFileToBytes(file);
                String contentType = getContentType(url);
                response200Header(dos, body.length, contentType);
                responseBody(dos, body);
            } else {
                // 파일 없으면 404
                byte[] body = "<h1>404 Not Found</h1>".getBytes();
                response404Header(dos, body.length);
                responseBody(dos, body);
            }
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response302HeaderWithCookie(DataOutputStream dos, String path, String cookie) {
        try {
            dos.writeBytes("HTTP/1.1 302 Found\r\n");
            dos.writeBytes("Location: " + path + "\r\n");
            dos.writeBytes("Set-Cookie: " + cookie + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response302Header(DataOutputStream dos, String path) {
        try {
            dos.writeBytes("HTTP/1.1 302 Found\r\n");
            dos.writeBytes("Location: " + path + "\r\n");
            dos.writeBytes("\r\n");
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

    private void response404Header(DataOutputStream dos, int lengthOfBodyContent) {
        try {
            dos.writeBytes("HTTP/1.1 404 Not Found \r\n");
            dos.writeBytes("Content-Type: text/html;charset=utf-8\r\n");
            dos.writeBytes("Content-Length: " + lengthOfBodyContent + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private byte[] readFileToBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            return fis.readAllBytes();
        }
    }

    private String getContentType(String url) {
        if (url.endsWith(".css")) return "text/css";
        if (url.endsWith(".js")) return "application/javascript";
        if (url.endsWith(".png")) return "image/png";
        if (url.endsWith(".jpg") || url.endsWith(".jpeg")) return "image/jpeg";
        if (url.endsWith(".html")) return "text/html";
        return "application/octet-stream";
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