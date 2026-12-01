package dk.sea.mytunesgroup5.BE;

import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private int id;
    private String name;
    private String totalTime;
    private List<Song> songs;

    public Playlist(int id, String name) {
        this.id = id;
        this.name = name;
        this.totalTime = "00:00";
        this.songs = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Song> getSongs() {
        return songs;
    }

    public void setSongs(List<Song> songs) {
        this.songs = songs;
    }

    public int getSongCount() { //matches songs colum
        return songs.size();
    }

    public String getTotalTime() {
        return totalTime;
    }

    public void setTotalTime(String totalTime){
        this.totalTime = totalTime;
    }

    @Override
    public String toString(){
        return name;
    }



}
