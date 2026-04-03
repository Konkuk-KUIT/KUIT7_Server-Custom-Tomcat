package http.response;

import http.HttpStatus;

public class HttpStatusLine {
    String httpVersion;
    HttpStatus httpStatus;

    public HttpStatusLine(String httpVersion, HttpStatus httpStatus) {
        this.httpVersion = httpVersion;
        this.httpStatus = httpStatus;
    }

    @Override
    public String toString() {
        return httpVersion + " " + httpStatus + "\r\n";
    }
}
