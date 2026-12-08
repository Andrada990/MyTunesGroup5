package dk.sea.mytunesgroup5.GUI;

import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.BLL.SongManager;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;

public class SongDialogController {

    @FXML private TextField txtTitle;
    @FXML private TextField txtArtist;
    @FXML private ComboBox<String> cmbCategory;
    @FXML private TextField txtDuration;
    @FXML private TextField txtFile;

    private final SongManager songManager = new SongManager();
    private Song songToEdit;
    @FXML
    public void initialize() {
        if (cmbCategory != null) {
            cmbCategory.setItems(FXCollections.observableArrayList(
                    "Pop", "Rock", "Metal", "Jazz", "Hip-Hop", "Electronic", "Classical", "Other"
            ));
        }
    }

    public void setSongToEdit(Song song) {
        this.songToEdit = song;
        if (song != null) {
            txtTitle.setText(song.getTitle());
            txtArtist.setText(song.getArtist());
            txtDuration.setText(song.getDuration());
            txtFile.setText(song.getFilePath());


            if (cmbCategory != null && song.getCategory() != null && !song.getCategory().isBlank()) {
                if (!cmbCategory.getItems().contains(song.getCategory())) {
                    cmbCategory.getItems().add(song.getCategory());
                }
                cmbCategory.setValue(song.getCategory());
            }
            }
        }

    @FXML
    private void onChooseClicked(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose an audio file!");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav")
        );
        Window owner = ((Node) actionEvent.getSource()).getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(owner);
        if (selectedFile != null) {
            txtFile.setText(selectedFile.getAbsolutePath());
        }
    }

    @FXML
    private void onSaveSongClicked(ActionEvent actionEvent) {
        String title = txtTitle.getText().trim();
        String artist = txtArtist.getText().trim();
        String duration = txtDuration.getText().trim();
        String filePath = txtFile.getText().trim();
        String category = (cmbCategory != null && cmbCategory.getValue() != null)
                ? cmbCategory.getValue().toString().trim()
                : "";

        if (title.isEmpty() || filePath.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Title and file path are required.").show();
            return;
        }

        try {
            if (songToEdit != null) {
                songToEdit.setTitle(title);
                songToEdit.setArtist(artist);
                songToEdit.setCategory(category);
                songToEdit.setDuration(duration);
                songToEdit.setFilePath(filePath);
                songManager.updateSong(songToEdit);
            } else {
                songManager.createSong(title, artist, category, duration, filePath);
            }
            closeWindow(actionEvent);
        } catch (MediaPlayerException e) {
            new Alert(Alert.AlertType.ERROR, "Could not save song: " + e.getMessage()).show();
        }
    }

    @FXML
    private void onCancelSongClicked(ActionEvent actionEvent) {
        closeWindow(actionEvent);
    }

    private void closeWindow(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }
}
