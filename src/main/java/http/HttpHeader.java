package http;

import java.io.BufferedReader;
import java.io.IOException;

public class HttpHeader {
     private int contentLength;
     private boolean login = false;

     public HttpHeader(BufferedReader br) throws IOException {
          String line = br.readLine();

          while( line != null && !line.isEmpty()){

               // 이 안에서 Content-Length 가져오는 로직
               if (line.startsWith("Content-Length")){
                    String[] split = line.split(" ");
                    contentLength = Integer.parseInt(split[1]);
               }

               if (line.startsWith("Cookie")){
                    String[] split = line.split(" ");
                    String cookie = split[1];
                    System.out.println("cookie = " + cookie);

                    if (cookie.contains("logined=true")){
                         System.out.println("cookie true!");
                         login = true;
                    }

               }

               line = br.readLine();
          }


     }

     public int getContentLength(){return this.contentLength;}
     public boolean loginIsTrue(){return this.login;}

}
