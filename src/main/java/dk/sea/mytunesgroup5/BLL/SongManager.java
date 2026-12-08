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

    public Song createSong(String title, String artist, String category, String duration, String filePath) throws MediaPlayerException {
        if (title == null || title.isBlank() || filePath == null || filePath.isBlank()) {
            throw new MediaPlayerException("A song needs a title and a file");
        }
        return songDAO.createSong(title.trim(), artist == null ? "" : artist.trim(),
                category == null ? "" : category.trim(), duration, filePath);
    }

    public void updateSong(Song song) throws MediaPlayerException {
        songDAO.updateSong(song);
    }

    public void deleteSong(Song selectedSong) throws MediaPlayerException {
        songDAO.deleteSong(selectedSong);
    }
}


