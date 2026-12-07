package dk.sea.mytunesgroup5.BLL;

import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;

public class MediaManager {
    private MediaPlayer mediaPlayer;

    public void playSong(Song song, double volume, Runnable onEndOfMedia) throws MediaPlayerException {
        if(song == null) return;

        if(mediaPlayer != null){
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        String uriString = new File(song.getFilePath()).toURI().toString();
        mediaPlayer = new MediaPlayer(new Media(uriString));
        mediaPlayer.setVolume(volume);
        mediaPlayer.setOnEndOfMedia(onEndOfMedia);
        mediaPlayer.play();

        }

    public void pause(){
        if(mediaPlayer != null){
            mediaPlayer.pause();
        }
    }

    public void resume(){
        if(mediaPlayer != null){
            mediaPlayer.play();
        }
    }

    public void stopAndDispose(){
        if(mediaPlayer != null){
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }

    public void seek(double seconds){
        if(mediaPlayer != null){
            mediaPlayer.seek(Duration.seconds(seconds));
        }
    }

    public void setVolume(double volume){
        if(mediaPlayer != null){
            mediaPlayer.setVolume(volume);
        }
    }

    public MediaPlayer.Status getStatus(){
        return(mediaPlayer != null) ? mediaPlayer.getStatus() : null;
    }

    public MediaPlayer getMediaPlayer(){
        return mediaPlayer;
    }
}
