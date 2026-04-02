package refactor;

import javax.swing.text.AbstractDocument;

public enum ContentType {

    HTML(".html", "text/html;charset=utf-8"),
    CSS(".css", "text/css;charset=utf-8"),
    JS(".js", "application/javascript");

    private final String extension;
    private final String value;

    ContentType(String extension, String value){
        this.extension = extension;
        this.value = value;
    }
    public String getValue(){
        return value;
    }
    public static ContentType fromPath(String path){
        for (ContentType type : values()){
            if(path.endsWith(type.extension)){
                return type;
            }
        }
        return HTML;
    }
}
