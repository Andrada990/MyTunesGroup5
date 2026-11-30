package dk.sea.mytunesgroup5.BLL;

import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.DAL.SongDAO;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import java.util.List;

public class PlaylistManager {
    private SongDAO songDAO = new SongDAO();
    public List<Song> getAllSongs() throws MediaPlayerException {
        return songDAO.loadAll();
    }
}
