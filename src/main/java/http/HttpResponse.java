package http;

import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HttpResponse {
    private DataOutputStream dos;
    private static final Logger log = Logger.getLogger(HttpResponse.class.getName());

    public HttpResponse(OutputStream out) {
        this.dos = new DataOutputStream(out);
    }

    //200 처리
    public void forward(String URI) throws IOException {
        try {
            byte[] body = Files.readAllBytes(new File("webapp" + URI).toPath());

            // CSS일 경우
            if (URI.endsWith(".css")) {
                response200cssHeader(dos, body.length);
                responseBody(dos,body);
            }
            else {
                response200Header(dos, body.length );
                responseBody(dos,body);
            }

        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }
    public void loginSuccess(){
        System.out.println("비밀번호가 일치합니다 !");
        try {
            dos.writeBytes("HTTP/1.1 302 FOUND \r\n");
            dos.writeBytes("Content-Type: text/html;charset=utf-8\r\n");
            dos.writeBytes("Location: "+ "/index.html\r\n");
            dos.writeBytes("Set-Cookie: logined=true;\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }
    public void loginFailed(){
        System.out.println("비밀번호가 일치하지 않습니다 !");
        try {
            dos.writeBytes("HTTP/1.1 302 FOUND \r\n");
            dos.writeBytes("Content-Type: text/html;charset=utf-8\r\n");
            dos.writeBytes("Location: "+ "/user/login_failed.html\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    // 302 처리
    public void redirect(String path){
        response302Header(dos,path );
    }


    private void response302Header(DataOutputStream dos, String Path) {
        try {
            dos.writeBytes("HTTP/1.1 302 FOUND \r\n");
            dos.writeBytes("Content-Type: text/html;charset=utf-8\r\n");
            dos.writeBytes("Location: "+ Path);
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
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
    private void response200cssHeader(DataOutputStream dos, int lengthOfBodyContent) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            dos.writeBytes("Content-Type: text/css \r\n");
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
