package dk.sea.mytunesgroup5.GUI;

import dk.sea.mytunesgroup5.BE.Playlist;
import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.BLL.MediaManager;
import dk.sea.mytunesgroup5.BLL.PlaylistManager;
import dk.sea.mytunesgroup5.BLL.SongManager;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import javafx.beans.binding.StringBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;


public class MyTunesController implements Initializable {

    public TableColumn colPlaylistName;
    public TableColumn colPlaylistSong;
    public TableColumn colPlaylistTime;
    private ListView<Song> lstPlaylistSongs;
    public Label lblPlaylistName;
    public Slider timeSlider;
    @FXML private Label lblCurrentTime;
    @FXML private Label lblTotalTime;
    @FXML private Label lblTitle;
    @FXML private Label lblArtist;
    @FXML private Button btnFilter;
    @FXML private TextField txtFilter;
    @FXML private TextField txtFile;
    @FXML private TableColumn colTitle;
    @FXML private TableColumn colArtist;
    @FXML private TableColumn colCategory;
    @FXML private TableColumn colDuration;
    @FXML private TableView<Song> tblSongs;
    @FXML private TableView<Playlist> tblPlaylist;
    @FXML private Label lblSongCount;
    @FXML private Button btnPlay;
    @FXML private Button btnMute;
    @FXML
    private Slider volumeSlider;
    private Song currentSong;
    private final PlaylistManager playlistManager = new PlaylistManager();
    private final SongManager sm = new SongManager();
    private final ObservableList<Song> allSongs = FXCollections.observableArrayList();
    private final ObservableList<Playlist> allPlaylists = FXCollections.observableArrayList();
    private final ObservableList<Song> playlistSongs = FXCollections.observableArrayList();
    private MediaPlayer mediaPlayer;
    private final MediaManager mediaManager = new MediaManager();
    private double previousVolume = 0.5;
    private List<Song> queue = new ArrayList<>();
    private int queueIndex = -1;
    private boolean preferPlaylistList = false;
    @FXML
    private ListView<String> playlistListView;




    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (colPlaylistName != null) {
            colPlaylistName.setCellValueFactory(new PropertyValueFactory<>("name"));
        }
        if (colPlaylistSong != null) {
            colPlaylistSong.setCellValueFactory(new PropertyValueFactory<>("songCount"));
        }
        if (colPlaylistTime != null) {
            colPlaylistTime.setCellValueFactory(new PropertyValueFactory<>("totalTime"));
        }

        try{
            allPlaylists.setAll(playlistManager.getAllPlaylists());
        } catch (MediaPlayerException e){
            throw new RuntimeException(e);
        }
        if (tblPlaylist != null) {
            tblPlaylist.setItems(allPlaylists);
        }
        if (lstPlaylistSongs != null) {
            lstPlaylistSongs.setItems(playlistSongs);
        }
        if (tblPlaylist != null) {
            tblPlaylist.getSelectionModel().selectedItemProperty().addListener((obs, oldPlaylist, selectedPlaylist) ->{
                if(selectedPlaylist != null) {
                    lblPlaylistName.setText(selectedPlaylist.getName());
                    try {
                        playlistSongs.setAll(playlistManager.getSongsForPlaylist(selectedPlaylist));
                        tblPlaylist.refresh();
                    } catch (MediaPlayerException e) {
                        new Alert(Alert.AlertType.ERROR, "Could not load songs: " + e.getMessage()).show();
                    }
                }
            });
        }


        if (colTitle != null) {
            colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        }
        if (colArtist != null) {
            colArtist.setCellValueFactory(new PropertyValueFactory<>("artist"));
        }
        if (colCategory != null) {
            colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        }
        if (colDuration != null) {
            colDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
        }

        try {
            allSongs.setAll(sm.getAllSongs());
        } catch (MediaPlayerException e) {
            throw new RuntimeException(e);
        }

        if (tblSongs != null) {
            tblSongs.setItems(allSongs);
        }
        if (lblSongCount != null) {
            lblSongCount.setText(allSongs.size() + " songs");
        }



        //changes the volume by using the slider
        if (volumeSlider != null) {
            volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                double volume = newVal.doubleValue();
                if (mediaPlayer != null) {
                    mediaPlayer.setVolume(newVal.doubleValue());
                }
                mediaManager.setVolume(volume);
                if(volume == 0){
                    btnMute.setText("\uD83D\uDD07");
                } else {
                    btnMute.setText("\uD83D\uDD0A");
                }
            });
        }

        if (tblSongs != null) {
            tblSongs.setItems(allSongs);
        }
        if (lblSongCount != null) {
            lblSongCount.setText(allSongs.size() + "songs");
        }
        if (txtFilter != null) {
            txtFilter.textProperty().addListener((obs, oldText, newText) -> {
                applyFilter(newText);
            });
        }
        if (lstPlaylistSongs != null){
            lstPlaylistSongs.setOnMouseClicked(e -> {
                preferPlaylistList = true;
                if(e.getClickCount() == 2){
                    playFrom(playlistSongs, lstPlaylistSongs.getSelectionModel().getSelectedIndex());
                }
            });
        }
        if (tblSongs != null){
            tblSongs.setOnMouseClicked(e -> {
                preferPlaylistList = false;
                if(e.getClickCount() == 2) {
                    playFrom(tblSongs.getItems(), tblSongs.getSelectionModel().getSelectedIndex());
                }
            });
        }
    }

    private void playFrom(List<Song> source, int index) {
        if(index < 0 || index >= source.size()) return;
        queue = new ArrayList<>(source);
        queueIndex = index;
        currentSong = queue.get(index);
        playSong(currentSong);
        btnPlay.setText("⏸");
    }

    private void applyFilter(String query) {
        String search = (query == null) ? "" : query.toLowerCase().trim(); //turn the input into an empty string if it's null
        //restores the unfiltered list
        if(search.isEmpty()){
            tblSongs.setItems(allSongs);
            lblSongCount.setText(allSongs.size() + " songs");
            return;
        }
        ObservableList<Song> matchingSongs = FXCollections.observableArrayList();
        for(Song song : allSongs){
            boolean matchesTitle = song.getTitle() != null && song.getTitle().toLowerCase().contains(search);
            boolean matchesArtist = song.getArtist() != null && song.getArtist().toLowerCase().contains(search);

            if (matchesTitle || matchesArtist) {
                matchingSongs.add(song);
            }
        }
        //displays the matching songs
        tblSongs.setItems(matchingSongs);
    }

    private void playSong(Song song) {
        if (song == null) return;
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }
        try {
            String uriString = new File(song.getFilePath()).toURI().toString();
            mediaPlayer = new MediaPlayer(new Media(uriString));
            double initialVolume = (volumeSlider != null) ? volumeSlider.getValue() : 0.5;
            mediaManager.playSong(song, initialVolume, () -> onNextClicked(null));
            bindPlayerToGUI();
            mediaPlayer.play();
            if (lblTitle != null) {
                lblTitle.setText(song.getTitle());
            }
            if (lblArtist != null) {
                lblArtist.setText(song.getArtist());
            }
            mediaPlayer.setOnEndOfMedia(() -> onNextClicked(null));
        } catch (MediaException | MediaPlayerException ex) {
            Logger.getLogger(MyTunesController.class.getName()).log(Level.SEVERE, null, ex);
            Alert alert = new Alert(Alert.AlertType.ERROR, song.getFilePath() + System.lineSeparator() + ex.getMessage());
            alert.show();
        }
    }

    private void bindPlayerToGUI() {
        // Binds the currentTimeProperty to a StringProperty on the label
            // The computeValue() calculates minutes and seconds from the
            // CurrentTimeProperty, which is a javafx Duration type.
            mediaPlayer.setVolume(volumeSlider.getValue());
            /*mediaPlayer.setVolume(volumeSlider.getValue());
            lblCurrentTime.textProperty().bind(
                    new StringBinding() {
                        {
                            // Makes the StringBinding listen for changes to
                            // the currentTimeProperty
                            super.bind(mediaPlayer.currentTimeProperty());
                        }*/
        MediaPlayer player = mediaManager.getMediaPlayer();
        if(player == null) return;
        lblCurrentTime.textProperty().bind(
                new StringBinding() {
                    {
                        super.bind(player.currentTimeProperty());
                    }
                    @Override
                    protected String computeValue() {
                        Duration currentTime = mediaPlayer.getCurrentTime();
                        if (currentTime == null || currentTime.isUnknown()) {
                            return "00:00";
                        }
                        int totalSeconds = (int) Math.floor(currentTime.toSeconds());
                        int minutes = totalSeconds / 60;
                        int seconds = totalSeconds % 60;
                        return String.format("%02d:%02d", minutes, seconds);
                    }
                });
        player.setOnReady(() -> {
            Duration total = player.getTotalDuration();
            int totalSec = (int) Math.floor(total.toSeconds());
            lblTotalTime.setText(String.format("%02d:%02d", totalSec / 60, totalSec % 60));
            timeSlider.setMax(total.toSeconds());
        });
        player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (!timeSlider.isValueChanging()) {
            timeSlider.setValue(newTime.toSeconds());
            }
        });
        timeSlider.setOnMouseReleased(event -> {
            mediaManager.seek(timeSlider.getValue());
        });
    }
    public void onPreviousClicked(ActionEvent actionEvent) {
        if (allSongs.isEmpty()) return;
        int index = tblSongs.getSelectionModel().getSelectedIndex() - 1;
        if (index < 0) {
            index = allSongs.size() - 1; // Wrap around to the last song
        }
        if(queue.isEmpty()) return;
        playFrom(queue, (queueIndex -1 + queue.size()) % queue.size());
        selectAndPlay(index);
    }

    private void selectAndPlay(int index){
        tblSongs.getSelectionModel().select(index);
        currentSong = allSongs.get(index);
        playSong(currentSong);
        btnPlay.setText("⏸");
    }
    public void onNextClicked(ActionEvent actionEvent){
        if (allSongs.isEmpty()) return;
        int index = tblSongs.getSelectionModel().getSelectedIndex() + 1;
        if (index >= allSongs.size()) {
            index = 0; // Wrap around to the first song
        }
        if (queue.isEmpty()) return;
        playFrom(queue, (queueIndex + 1) % queue.size());
        selectAndPlay(index);
    }

    public void onMuteClicked(ActionEvent actionEvent) {
        if(volumeSlider.getValue() > 0){
            //saves the current volume and mutes
            previousVolume = volumeSlider.getValue();
            volumeSlider.setValue(0);
            btnMute.setText("\uD83D\uDD07");
        } else {
            //restore the saved volume
            volumeSlider.setValue(previousVolume > 0 ? previousVolume : 0.5);
            btnMute.setText("\uD83D\uDD0A");
        }
    }

    public void onNewPlaylistClicked(ActionEvent actionEvent) {
        try {
            URL fxmlUrl = getClass().getResource("/dk/sea/mytunesgroup5/playlist.fxml");
                    if (fxmlUrl == null) {
                        System.err.println("Cannot find playlist.fxml file!");
                        return;
                    }
                    Parent root = FXMLLoader.load(fxmlUrl);
                    Stage stage = new Stage();
                    stage.setTitle("New Playlist");
                    stage.setScene(new Scene(root));
                    stage.show();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            public void onDeleteSongFromPlaylistClicked(ActionEvent actionEvent) {
                Playlist selectedPlaylist = tblPlaylist.getSelectionModel().getSelectedItem();
                int index = lstPlaylistSongs.getSelectionModel().getSelectedIndex();
                if (selectedPlaylist == null || index < 0) return;
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete the song from playlist?");
                Optional<ButtonType> result = confirm.showAndWait();

                Song selectedSong = playlistSongs.get(index);
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    try {
                        playlistManager.removeSongFromPlaylist(selectedPlaylist, selectedSong);
                        playlistSongs.remove(index);
                        tblPlaylist.refresh();
                    } catch (MediaPlayerException e) {
                        new Alert(Alert.AlertType.ERROR, " Could not remove song: " + e.getMessage()).show();
                    }
                }
            }

            public void onNewSongClicked(ActionEvent actionEvent) {
                try {
                    URL fxmlUrl = getClass().getResource("/dk/sea/mytunesgroup5/song.fxml");
                    if (fxmlUrl == null) {
                        System.err.println("Cannot find song.fxml file!");
                        return;
                    }
                    Parent root = FXMLLoader.load(fxmlUrl);
                    Stage stage = new Stage();
                    stage.setTitle("New Song");
                    stage.setScene(new Scene(root));
                    stage.show();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            public void onEditPlaylistClicked(ActionEvent actionEvent) {
                try {
                    URL fxmlUrl = getClass().getResource("/dk/sea/mytunesgroup5/playlist.fxml");
                    if (fxmlUrl == null) {
                        System.err.println("Cannot find playlist.fxml file!");
                        return;
                    }
                    Parent root = FXMLLoader.load(fxmlUrl);
                    Stage stage = new Stage();
                    stage.setTitle("Edit Playlist");
                    stage.setScene(new Scene(root));
                    stage.show();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }


            public void onEditSongClicked(ActionEvent actionEvent) {
                Song selectedSong = tblSongs.getSelectionModel().getSelectedItem();
                if (selectedSong == null) {
                    new Alert(Alert.AlertType.WARNING, "Please select a song to edit.").show();
                    return;
                }

                try {
                    URL fxmlUrl = getClass().getResource("/dk/sea/mytunesgroup5/song.fxml");
                    if (fxmlUrl == null) {
                        System.err.println("Cannot find song.fxml file!");
                        return;
                    }

                    FXMLLoader loader = new FXMLLoader(fxmlUrl);
                    Parent root = loader.load();

                    SongDialogController controller = loader.getController();
                    controller.setSongToEdit(selectedSong);

                    Stage stage = new Stage();
                    stage.setTitle("Edit Song");
                    stage.setScene(new Scene(root));
                    stage.showAndWait();

                    // Ablak bezárása után frissítjük a táblát
                    allSongs.setAll(sm.getAllSongs());
                    tblSongs.refresh();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            public void onDeletePlaylistClicked(ActionEvent actionEvent) {
                Playlist selectedPlaylist = tblPlaylist.getSelectionModel().getSelectedItem();
                if(selectedPlaylist == null) return;
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "Are you sure you want to delete the playlist?");
                Optional<ButtonType> result = confirm.showAndWait();
                if(result.isPresent() && result.get() == ButtonType.OK){
                    try{
                        playlistManager.deletePlaylist(selectedPlaylist);
                        allPlaylists.remove(selectedPlaylist);
                        playlistSongs.clear();
                        lblPlaylistName.setText("");
                    } catch (MediaPlayerException e){
                        new Alert(Alert.AlertType.ERROR,
                                "Could not delete playlist: " + e.getMessage()).show();
                    }
                }
            }

            public void onDeleteSongClicked(ActionEvent actionEvent){
            Song selectedSong = tblSongs.getSelectionModel().getSelectedItem();
            if (selectedSong == null) {
                return; //nothing selected
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete the song?");
            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    sm.deleteSong(selectedSong);
                    //stops the current audio and clears the title and artist if the deleted song was playing
                    if (selectedSong.equals(currentSong) && mediaPlayer != null) {
                        mediaPlayer.stop();
                        mediaPlayer.dispose();
                        if (selectedSong.equals(currentSong)) {
                            mediaManager.stopAndDispose();
                            currentSong = null;
                            btnPlay.setText("▶");
                            lblTitle.setText("");
                            lblArtist.setText("");
                        }
                        allSongs.remove(selectedSong);
                        lblSongCount.setText(allSongs.size() + "songs");
                    }
                }catch(MediaPlayerException e){
                        Logger.getLogger(MyTunesController.class.getName()).log(Level.SEVERE, null, e);
                        Alert alert = new Alert
                                (Alert.AlertType.ERROR, " Could not delete song " + e.getMessage());
                        alert.show();
                    }
                }
            }

        public void onPlayClicked (ActionEvent actionEvent) {
            MediaPlayer.Status status = mediaManager.getStatus();
            if (status == MediaPlayer.Status.PLAYING) {
                mediaManager.pause();
                if (btnPlay != null) btnPlay.setText("▶");
                return;
            }
            if (status == MediaPlayer.Status.PAUSED) {
                mediaManager.resume();
                if (btnPlay != null) btnPlay.setText("⏸");
                return;
            }

            if (preferPlaylistList && lstPlaylistSongs != null && lstPlaylistSongs.getSelectionModel().getSelectedIndex() >= 0) {
                playFrom(playlistSongs, lstPlaylistSongs.getSelectionModel().getSelectedIndex());
            } else if (tblSongs != null && !tblSongs.getItems().isEmpty()) {
                int idx = Math.max(tblSongs.getSelectionModel().getSelectedIndex(), 0);
                playFrom(tblSongs.getItems(), idx);
            } else if (!allSongs.isEmpty()) {
                playFrom(allSongs, 0);
            }
        }


        public void onCancelPlaylistClicked (ActionEvent actionEvent){
            Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            stage.close();
        }
        public void onSavePlaylistClicked (ActionEvent actionEvent){
        }

        public void onAddSongToPlaylistClicked (ActionEvent actionEvent){
            Playlist selectedPlaylist = tblPlaylist.getSelectionModel().getSelectedItem();
            Song selectedSong = tblSongs.getSelectionModel().getSelectedItem();
            if (selectedPlaylist == null || selectedSong == null) return;
            try {
                playlistManager.addSongToPlaylist(selectedPlaylist, selectedSong);
                playlistSongs.add(selectedSong);
                tblPlaylist.refresh();
            } catch (MediaPlayerException e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage()).show();}
            }
        }