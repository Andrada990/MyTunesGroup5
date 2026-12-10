package dk.sea.mytunesgroup5.GUI;

import dk.sea.mytunesgroup5.BE.Playlist;
import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.BLL.MediaManager;
import dk.sea.mytunesgroup5.BLL.PlaylistManager;
import dk.sea.mytunesgroup5.BLL.SongManager;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import dk.sea.mytunesgroup5.Util.TimeFormatter;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;


public class MyTunesController implements Initializable {

    @FXML
    private TableColumn<Playlist, String> colPlaylistName;
    @FXML
    private TableColumn<Playlist, Integer> colPlaylistSong;
    @FXML
    private TableColumn<Playlist, String> colPlaylistTime;
    @FXML
    private ListView<Song> lstPlaylistSongs;
    @FXML
    private Label lblPlaylistName;
    @FXML
    private Slider timeSlider;
    @FXML
    private Label lblCurrentTime;
    @FXML
    private Label lblTotalTime;
    @FXML
    private Label lblTitle;
    @FXML
    private Label lblArtist;
    @FXML
    private TextField txtFilter;
    @FXML
    private TableColumn<Song, String> colTitle;
    @FXML
    private TableColumn<Song, String> colArtist;
    @FXML
    private TableColumn<Song, String> colCategory;
    @FXML
    private TableColumn<Song, String> colDuration;
    @FXML
    private TableView<Song> tblSongs;
    @FXML
    private TableView<Playlist> tblPlaylist;
    @FXML
    private Label lblSongCount;
    @FXML
    private Button btnPlay;
    @FXML
    private Button btnMute;
    @FXML
    private Slider volumeSlider;
    private Song currentSong;
    private final PlaylistManager playlistManager = new PlaylistManager();
    private final SongManager sm = new SongManager();
    private final ObservableList<Song> allSongs = FXCollections.observableArrayList();
    private final ObservableList<Playlist> allPlaylists = FXCollections.observableArrayList();
    private final ObservableList<Song> playlistSongs = FXCollections.observableArrayList();
    private final MediaManager mediaManager = new MediaManager();
    private double previousVolume = 0.5;
    private List<Song> queue = new ArrayList<>();
    private int queueIndex = -1;
    private boolean preferPlaylistList = false;


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colPlaylistName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPlaylistSong.setCellValueFactory(new PropertyValueFactory<>("songCount"));
        colPlaylistTime.setCellValueFactory(data -> new SimpleStringProperty(playlistManager.getTotalTime(data.getValue())));

        try {
            allPlaylists.setAll(playlistManager.getAllPlaylists());
        } catch (MediaPlayerException e) {
            new Alert(Alert.AlertType.ERROR, "Could not load data: " + e.getMessage()).show();
        }

        tblPlaylist.setItems(allPlaylists);

        lstPlaylistSongs.setItems(playlistSongs);

        tblPlaylist.getSelectionModel().selectedItemProperty().addListener((obs, oldPlaylist, selectedPlaylist) -> {
            if (selectedPlaylist != null) {
                lblPlaylistName.setText(selectedPlaylist.getName());
                try {
                    playlistSongs.setAll(playlistManager.getSongsForPlaylist(selectedPlaylist));
                    tblPlaylist.refresh();
                } catch (MediaPlayerException e) {
                    new Alert(Alert.AlertType.ERROR, "Could not load songs: " + e.getMessage()).show();
                }
            }
        });


        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colArtist.setCellValueFactory(new PropertyValueFactory<>("artist"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));

        try {
            allSongs.setAll(sm.getAllSongs());
        } catch (MediaPlayerException e) {
            new Alert(Alert.AlertType.ERROR, "Could not load songs: " + e.getMessage()).show();
        }

        tblSongs.setItems(allSongs);
        lblSongCount.setText(allSongs.size() + " songs");


        //changes the volume by using the slider
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double volume = newVal.doubleValue();
            mediaManager.setVolume(volume);
            if (volume == 0) {
                btnMute.setText("\uD83D\uDD07");
            } else {
                btnMute.setText("\uD83D\uDD0A");
            }
        });

        txtFilter.textProperty().addListener((obs, oldText, newText) -> applyFilter(newText));

        lstPlaylistSongs.setOnMouseClicked(e -> {
            preferPlaylistList = true;
            if (e.getClickCount() == 2) {
                playFrom(playlistSongs, lstPlaylistSongs.getSelectionModel().getSelectedIndex());
            }
        });

        tblSongs.setOnMouseClicked(e -> {
            preferPlaylistList = false;
            if (e.getClickCount() == 2) {
                playFrom(tblSongs.getItems(), tblSongs.getSelectionModel().getSelectedIndex());
            }
        });
    }

    /**
     * Starts playing a song from a list. The list is copied into the queue, so
     * next and previous stay inside the list the song was started from.
     *
     * @param source the list the song was chosen from
     * @param index  the position of the song in that list
     */
    private void playFrom(List<Song> source, int index) {
        if (index < 0 || index >= source.size()) return;
        queue = new ArrayList<>(source);
        queueIndex = index;
        currentSong = queue.get(index);
        playSong(currentSong);
        btnPlay.setText("⏸");
    }

    /**
     * Shows only the songs whose title or artist contains the search text
     * (not case-sensitive). An empty search shows all songs again.
     */
    private void applyFilter(String query) {
        String search = (query == null) ? "" : query.toLowerCase().trim(); //turn the input into an empty string if it's null
        //restores the unfiltered list
        if (search.isEmpty()) {
            tblSongs.setItems(allSongs);
            lblSongCount.setText(allSongs.size() + " songs");
            return;
        }
        ObservableList<Song> matchingSongs = FXCollections.observableArrayList();
        for (Song song : allSongs) {
            boolean matchesTitle = song.getTitle() != null && song.getTitle().toLowerCase().contains(search);
            boolean matchesArtist = song.getArtist() != null && song.getArtist().toLowerCase().contains(search);

            if (matchesTitle || matchesArtist) {
                matchingSongs.add(song);
            }
        }
        //displays the matching songs
        tblSongs.setItems(matchingSongs);
    }

    /**
     * Plays one song through the MediaManager and shows its title and artist.
     * If the file can't be played, an error alert is shown.
     */
    private void playSong(Song song) {
        if (song == null) return;
        try {
            // when the song ends, the next one starts automatically
            mediaManager.playSong(song, volumeSlider.getValue(), this::onNextClicked);
            bindPlayerToGUI();
            lblTitle.setText(song.getTitle());
            lblArtist.setText(song.getArtist());
        } catch (MediaPlayerException mpe) {
            Logger.getLogger(MyTunesController.class.getName()).log(Level.SEVERE, null, mpe);
            new Alert(Alert.AlertType.ERROR, song.getFilePath() + String.format("%n") + mpe.getMessage()).show();

        }

    }

    /**
     * Connects the player to the time label and the time slider: the label
     * shows the current time, the slider follows the song and can be used to seek.
     */
    private void bindPlayerToGUI() {
        MediaPlayer player = mediaManager.getMediaPlayer();
        if (player == null) return;
        lblCurrentTime.textProperty().bind(
                new StringBinding() {
                    {
                        super.bind(player.currentTimeProperty());
                    }


                    @Override
                    protected String computeValue() {
                        Duration currentTime = player.getCurrentTime();
                        if (currentTime == null || currentTime.isUnknown()) {
                            return "00:00";
                        }
                        int totalSeconds = (int) Math.floor(currentTime.toSeconds());

                        return TimeFormatter.format(totalSeconds);

                    }
                }
        );
        player.setOnReady(() -> {
            Duration total = player.getTotalDuration();
            int totalSec = (int) Math.floor(total.toSeconds());
            lblTotalTime.setText(TimeFormatter.format(totalSec));
            timeSlider.setMax(total.toSeconds());
        });

        player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (!timeSlider.isValueChanging()) {
                timeSlider.setValue(newTime.toSeconds());
            }
        });

        timeSlider.setOnMouseReleased(event -> mediaManager.seek(timeSlider.getValue()));


    }


    public void onPreviousClicked() {
        if (queue.isEmpty()) return;
        // adding queue.size() keeps the number positive, so index 0 wraps to the last song
        playFrom(queue, (queueIndex - 1 + queue.size()) % queue.size());
    }


    public void onNextClicked() {
        if (queue.isEmpty()) return;
        // % makes the index wrap around to 0 after the last song
        playFrom(queue, (queueIndex + 1) % queue.size());
    }


    public void onMuteClicked() {
        if (volumeSlider.getValue() > 0) {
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

    public void onNewPlaylistClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/dk/sea/mytunesgroup5/playlist.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("New Playlist");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblPlaylist.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            Playlist created = loader.<PlaylistController>getController().getResult();
            if (created != null) {
                allPlaylists.add(created);
            }
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not open the playlist window: " + e.getMessage()).show();
        }

    }

    public void onDeleteSongFromPlaylistClicked() {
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

    public void onNewSongClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/dk/sea/mytunesgroup5/song.fxml"));

            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("New Song");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblSongs.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            Song created = loader.<SongController>getController().getResult();
            if (created != null) {
                allSongs.add(created);
                lblSongCount.setText(allSongs.size() + " songs");
            }
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Could not open the song window: " + e.getMessage()).show();

        }
    }

    public void onEditPlaylistClicked() {
        Playlist selectedPlaylist = tblPlaylist.getSelectionModel().getSelectedItem();
        if (selectedPlaylist == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/dk/sea/mytunesgroup5/playlist.fxml"));
            Parent root = loader.load();
            loader.<PlaylistController>getController().setPlaylist(selectedPlaylist);

            Stage stage = new Stage();
            stage.setTitle("Edit Playlist");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblPlaylist.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            tblPlaylist.refresh();
            lblPlaylistName.setText(selectedPlaylist.getName());
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not open the playlist window: " + e.getMessage()).show();
        }
    }

    public void onEditSongClicked() {
        Song selectedSong = tblSongs.getSelectionModel().getSelectedItem();
        if (selectedSong == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/dk/sea/mytunesgroup5/song.fxml"));
            Parent root = loader.load();

            loader.<SongController>getController().setSong(selectedSong);
            Stage stage = new Stage();
            stage.setTitle("Edit Song");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblSongs.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            tblSongs.refresh();
            lstPlaylistSongs.refresh();
            tblPlaylist.refresh();
            if (selectedSong.equals(currentSong)) {
                lblTitle.setText(selectedSong.getTitle());
                lblArtist.setText(selectedSong.getArtist());
            }
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Could not open the song window: " + e.getMessage()).show();
        }
    }

    public void onDeletePlaylistClicked() {
        Playlist selectedPlaylist = tblPlaylist.getSelectionModel().getSelectedItem();
        if (selectedPlaylist == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete the playlist?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                playlistManager.deletePlaylist(selectedPlaylist);
                allPlaylists.remove(selectedPlaylist);
                playlistSongs.clear();
                lblPlaylistName.setText("");
            } catch (MediaPlayerException e) {
                new Alert(Alert.AlertType.ERROR,
                        "Could not delete playlist: " + e.getMessage()).show();
            }
        }


    }

    /**
     * Deletes the selected song from the database after the user confirms.
     * If the song is playing, playback is stopped. The song is then removed
     * from every list on screen, including the playlists that contained it.
     */
    public void onDeleteSongClicked() {
        Song selectedSong = tblSongs.getSelectionModel().getSelectedItem();
        if (selectedSong == null) {
            return; //nothing selected
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete the song?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // delete from the database
                sm.deleteSong(selectedSong);

                //stops the current audio and clears the title and artist if the deleted song was playing
                if (selectedSong.equals(currentSong)) {
                    mediaManager.stopAndDispose();
                    currentSong = null;
                    btnPlay.setText("▶");
                    lblTitle.setText("");
                    lblArtist.setText("");

                }
                allSongs.remove(selectedSong);
                playlistSongs.remove(selectedSong);
                // removes the song from the playlist too
                for (Playlist p : allPlaylists) {
                    p.getSongs().remove(selectedSong);
                }
                tblPlaylist.refresh();
                lblSongCount.setText(allSongs.size() + " songs");
            } catch (MediaPlayerException e) {
                Logger.getLogger(MyTunesController.class.getName()).log(Level.SEVERE, null, e);
                Alert alert = new Alert
                        (Alert.AlertType.ERROR, "Could not delete song: " + e.getMessage());
                alert.show();
            }
        }
    }

    /** Play/pause button: pauses, resumes, or starts a new song depending on the player status. */
    public void onPlayClicked() {
        MediaPlayer.Status status = mediaManager.getStatus();
        if (status == MediaPlayer.Status.PLAYING) {
            mediaManager.pause();
            btnPlay.setText("▶");
            return;
        }
        if (status == MediaPlayer.Status.PAUSED) {
            mediaManager.resume();
            btnPlay.setText("⏸");
            return;
        }
        if (preferPlaylistList && lstPlaylistSongs.getSelectionModel().getSelectedIndex() >= 0) {
            playFrom(playlistSongs, lstPlaylistSongs.getSelectionModel().getSelectedIndex());
        } else if (!tblSongs.getItems().isEmpty()) {
            // Math.max makes sure we start at the first song if nothing is selected (-1)
            playFrom(tblSongs.getItems(), Math.max(tblSongs.getSelectionModel().getSelectedIndex(), 0));
        }

    }

    /**
     * Adds the song selected in the song table to the selected playlist.
     * The song is saved in the database through the PlaylistManager and then
     * shown in the right-hand list. The song itself stays in the song table.
     */
    public void onAddSongToPlaylistClicked() {
        Playlist selectedPlaylist = tblPlaylist.getSelectionModel().getSelectedItem();
        Song selectedSong = tblSongs.getSelectionModel().getSelectedItem();
        // do nothing unless both a playlist and a song are selected
        if (selectedPlaylist == null || selectedSong == null) return;

        try {
            // save the link between the playlist and the song in the database
            playlistManager.addSongToPlaylist(selectedPlaylist, selectedSong);
            // show the song in the playlist's song list
            playlistSongs.add(selectedSong);
            // update the Songs and Time columns of the playlist table
            tblPlaylist.refresh();
        } catch (MediaPlayerException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    public void onMoveSongUpClicked() {
        moveSelectedSong(-1);
    }

    public void onMoveSongDownClicked() {
        moveSelectedSong(1);
    }

    /**
     * Moves the selected song in the playlist and saves the new order.
     *
     * @param direction -1 to move up, 1 to move down
     */
    private void moveSelectedSong(int direction) {
        Playlist selectedPlaylist = tblPlaylist.getSelectionModel().getSelectedItem();
        int index = lstPlaylistSongs.getSelectionModel().getSelectedIndex();
        int newIndex = index + direction;
        // stop if nothing is selected or the song is already first/last
        if (selectedPlaylist == null || index < 0 || newIndex < 0 || newIndex >= playlistSongs.size()) return;
        // swap on screen first, then save to the database
        Collections.swap(playlistSongs, index, newIndex);
        try {
            playlistManager.saveSongOrder(selectedPlaylist, playlistSongs);
            lstPlaylistSongs.getSelectionModel().select(newIndex);
        } catch (MediaPlayerException e) {
            // saving failed: swap back so the screen matches the database
            Collections.swap(playlistSongs, index, newIndex);
            new Alert(Alert.AlertType.ERROR, "Could not move song: " + e.getMessage()).show();
        }
    }
}





