package http;

import java.io.DataOutputStream;
import java.io.IOException;

public class HttpStatusLine {
    private HttpVersion httpVersion;
    private HttpStatus httpStatus;

    public static void addStatusLine(DataOutputStream dos, HttpStatus httpStatus) throws IOException {
        dos.writeBytes("HTTP/1.1 " + httpStatus.getHttpStatus() + "\r\n");
    }
}
