package dk.sea.mytunesgroup5.GUI;

import dk.sea.mytunesgroup5.BE.Playlist;
import dk.sea.mytunesgroup5.BLL.PlaylistManager;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PlaylistController {
    private final PlaylistManager playlistManager = new PlaylistManager();
    @FXML private TextField txtTitle;
    private Playlist editingPlaylist;
    private Playlist result;

    public Playlist getResult(){
        return result;
    }

    public void setPlaylist(Playlist playlist){
        this.editingPlaylist = playlist;
        txtTitle.setText(playlist.getName());
    }

    public void onCancelPlaylistClicked() {
        result = null;
        close();
    }

    public void onSavePlaylistClicked() {
        String name = txtTitle.getText();
        if (name == null || name.isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Please enter a name.").show();
            return;
        }
        try {
            if (editingPlaylist == null) {
                result = playlistManager.createPlaylist(name.trim());
            } else {
                playlistManager.renamePlaylist(editingPlaylist, name.trim());
                result = editingPlaylist;
            }
            close();
        } catch (MediaPlayerException e) {
            new Alert(Alert.AlertType.ERROR, "Could not save playlist: " + e.getMessage()).show();
        }
    }

    private void close(){
        ((Stage) txtTitle.getScene().getWindow()).close();
    }

}

