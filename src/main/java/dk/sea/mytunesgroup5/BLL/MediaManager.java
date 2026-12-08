package dk.sea.mytunesgroup5.BLL;

import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;

public class MediaManager {
    private MediaPlayer mediaPlayer;

    public void playSong(Song song, double volume, Runnable onEndOfMedia) throws MediaPlayerException {
        if(song == null) return;
        File file = new File(song.getFilePath());
        if(!file.exists()){
            throw new MediaPlayerException("File not found: " + song.getFilePath());
        }
        if(mediaPlayer != null){
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }
        try{
            mediaPlayer = new MediaPlayer(new Media(file.toURI().toString()));
        } catch(MediaException e){
            throw new MediaPlayerException("Could not play " + song.getFilePath(), e);
        }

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
