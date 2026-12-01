package dk.sea.mytunesgroup5.BLL;

import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.DAL.SongDAO;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;

import java.util.List;

public class SongManager {
    private final SongDAO songDAO = new SongDAO();

    public List<Song> getAllSongs() throws MediaPlayerException {
        return songDAO.loadAll();
    }

    public void createSong(String title, String artist, String category, String duration, String filePath) throws MediaPlayerException {
        songDAO.createSong(title, artist, category, duration, filePath);
    }

    public void updateSong(Song song) throws MediaPlayerException {
        songDAO.updateSong(song);
    }

    public void deleteSong(Song selectedSong) throws MediaPlayerException {
        songDAO.deleteSong(selectedSong);
    }
}
