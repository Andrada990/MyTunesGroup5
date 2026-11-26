package dk.sea.mytunesgroup5.Util;

public class MediaPlayerException extends Exception{
    public MediaPlayerException(String message){
        super(message);
    }

    public MediaPlayerException(String message, Throwable cause){
        super(message, cause);
    }

}
