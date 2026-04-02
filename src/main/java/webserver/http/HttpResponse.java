package webserver.http;

import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

//클라이언트에게 응답 메시지를 써주는 클래스
public class HttpResponse {
    private final DataOutputStream dos;

    public HttpResponse(DataOutputStream dos) {
        this.dos = dos;
    }

    //Html 파일 보여주는 함수
    public void forward(String path) throws IOException {
        File file = new File("./webapp" + path);

        if (!file.exists()) {
            sendStatus(HttpStatus.NOT_FOUND);
            return;
        }
        byte[] body = Files.readAllBytes(file.toPath());

        writeStartLine(HttpStatus.OK);
        
        // Content-Type 처리(html, css)
        if (path.endsWith(".css")) {
            writeHeader(HttpHeader.CONTENT_TYPE, "text/css;charset=utf-8");
        } else {
            writeHeader(HttpHeader.CONTENT_TYPE, "text/html;charset=utf-8");
        }
        
        writeHeader(HttpHeader.CONTENT_LENGTH, String.valueOf(body.length));
        
        endHeaders();

        //내용
        dos.write(body);
        dos.flush();
    }


    //HttpStatus.FOUND 보고 302로 리다이렉트하는 함수
    public void redirect(String location) throws IOException {
        writeStartLine(HttpStatus.FOUND);
        writeHeader(HttpHeader.LOCATION, location);
        endHeaders();
        dos.flush();
    }


    //쿠키와 함께 리다이렉트하는 함수
    public void redirectWithCookie(String location) throws IOException {
        writeStartLine(HttpStatus.FOUND);
        writeHeader(HttpHeader.SET_COOKIE, "logined=true");
        writeHeader(HttpHeader.LOCATION, location);
        endHeaders();
        dos.flush();
    }



    //상태만 응답 (404등)
    private void sendStatus(HttpStatus status) throws IOException {
        writeStartLine(status);
        endHeaders();
        dos.flush();
    }

    private void writeStartLine(HttpStatus httpStatus) throws IOException {
        dos.writeBytes("HTTP/1.1 "+httpStatus.getStatus()+"\r\n");
    }

    private void writeHeader(HttpHeader httpHeader, String value) throws  IOException {
        dos.writeBytes(httpHeader.getValue() +": " + value + "\r\n");
    }
    private void endHeaders() throws IOException {
        dos.writeBytes("\r\n");
    }


}
