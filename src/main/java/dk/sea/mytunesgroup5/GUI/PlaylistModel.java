package dk.sea.mytunesgroup5.GUI;

import dk.sea.mytunesgroup5.BE.Playlist;
import dk.sea.mytunesgroup5.BLL.PlaylistManager;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class PlaylistModel {
    private final PlaylistManager playlistManager = new PlaylistManager();
    private final ObservableList<Playlist> playlists = FXCollections.observableArrayList();

    public PlaylistModel() throws MediaPlayerException {
        playlists.addAll(playlistManager.getAllPlaylists());
    }

    public ObservableList<Playlist> getObservablePlaylists(){
        return playlists;
    }

    public void createPlaylist(String title) throws MediaPlayerException {
        Playlist created = playlistManager.createPlaylist(title);
        playlists.add(created);
    }
}


