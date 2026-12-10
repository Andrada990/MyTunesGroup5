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
            // editingPlaylist is null when the window was opened with "New..."
            if (editingPlaylist == null) {
                // create the playlist in the database; result is the new Playlist object
                result = playlistManager.createPlaylist(name.trim());
            } else {
                // "Edit..." was used, so change the name of the existing playlist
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

