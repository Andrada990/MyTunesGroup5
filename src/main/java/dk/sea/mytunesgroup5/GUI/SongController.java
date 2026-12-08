package dk.sea.mytunesgroup5.GUI;

import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.BLL.SongManager;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import dk.sea.mytunesgroup5.Util.TimeFormatter;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;


public class SongController implements Initializable {
    @FXML private TextField txtTitle;
    @FXML private TextField txtArtist;
    @FXML private TextField txtTime;
    @FXML private TextField txtFile;
    @FXML private ComboBox<String> cmbbCategory;
    private Song editingSong;
    private final SongManager sm = new SongManager();
    private MediaPlayer duration;
    private Song songResult;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbbCategory.setItems(FXCollections.observableArrayList(
                "Pop", "Rock", "Hip-Hop", "Electronic", "Jazz", "Classic", "Other"));
        cmbbCategory.setEditable(true);
        txtTime.setEditable(false);
        txtFile.setEditable(false);
        txtTime.setText("00:00");
    }
    public Song getResult() {
        return songResult;
    }

    public void onCancelSongClicked() {
        songResult = null;
        close();
    }

    public void onSaveSongClicked() {
        if(txtTitle.getText().isBlank() || txtFile.getText().isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Please enter a title and choose a file.").show();
            return;
        }
        try{
            if(editingSong == null){
                songResult = sm.createSong(
                  txtTitle.getText(),
                  txtArtist.getText(),
                  cmbbCategory.getEditor().getText(),
                  txtTime.getText(),
                  txtFile.getText());
            } else {
                editingSong.setTitle(txtTitle.getText().trim());
                editingSong.setArtist(txtArtist.getText().trim());
                editingSong.setCategory(cmbbCategory.getEditor().getText().trim());
                editingSong.setDuration(txtTime.getText());
                editingSong.setFilePath(txtFile.getText());
                sm.updateSong(editingSong);
                songResult = editingSong;
            }
            close();
        } catch (MediaPlayerException e) {
            new Alert(Alert.AlertType.ERROR, " Could not save song: " + e.getMessage()).show();
        }
    }

    public void close(){
        if(duration != null){
            duration.dispose();
        }
        ((Stage)txtTitle.getScene().getWindow()).close();
    }

    public void onChooseClicked() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio files", "*.mp3", "*.wav"));
        File file = fc.showOpenDialog(txtFile.getScene().getWindow());
        if(file == null) return;

        txtFile.setText(file.getAbsolutePath());

        if(txtTitle.getText().isBlank()){
            String name = file.getName();
            int i = name.lastIndexOf('.');
            txtTitle.setText(i > 0 ? name.substring(0, i) : name);
        }
        readDuration(file);
    }

    private void readDuration(File file){
        try{
            duration = new MediaPlayer(new Media(file.toURI().toString()));
            duration.setOnReady(() -> {
                int sec = (int) Math.floor(duration.getTotalDuration().toSeconds());
                txtTime.setText(TimeFormatter.format(sec));
                duration.dispose();
            });
            duration.setOnError(() -> txtTime.setText("00:00"));
        } catch (MediaException e) {
            txtTime.setText("00:00");

        }
    }

    public void setSong(Song song){
        this.editingSong = song;
        txtTitle.setText(song.getTitle());
        txtArtist.setText(song.getArtist());
        cmbbCategory.getEditor().setText(song.getCategory());
        txtTime.setText(song.getDuration());
        txtFile.setText(song.getFilePath());
    }


}
