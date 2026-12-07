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
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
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
    @FXML private ListView<Song> lstPlaylistSongs;
    public Label lblPlaylistName;
    public Slider timeSlider;
    @FXML private Label lblCurrentTime;
    @FXML private Label lblTotalTime;
    @FXML private Label lblTitle;
    @FXML private Label lblArtist;
    @FXML private Button btnFilter;
    @FXML private TextField txtFilter;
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
    private final MediaManager mediaManager = new MediaManager();
    private double previousVolume = 0.5;
    private List<Song> queue = new ArrayList<>();
    private int queueIndex = -1;
    private boolean preferPlaylistList = false;
    @FXML
    private ListView<String> playlistListView;



    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colPlaylistName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPlaylistSong.setCellValueFactory(new PropertyValueFactory<>("songCount"));
        colPlaylistTime.setCellValueFactory(new PropertyValueFactory<>("totalTime"));

        try{
            allPlaylists.setAll(playlistManager.getAllPlaylists());
        } catch (MediaPlayerException e){
            throw new RuntimeException(e);
        }
        tblPlaylist.setItems(allPlaylists);

        lstPlaylistSongs.setItems(playlistSongs);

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



        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colArtist.setCellValueFactory(new PropertyValueFactory<>("artist"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));

        try {
            allSongs.setAll(sm.getAllSongs());
        } catch (MediaPlayerException e) {
            throw new RuntimeException(e);
        }

        tblSongs.setItems(allSongs);
        lblSongCount.setText(allSongs.size() + " songs");



        //changes the volume by using the slider
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double volume = newVal.doubleValue();
            mediaManager.setVolume(volume);
            if(volume == 0){
                btnMute.setText("\uD83D\uDD07");
            } else {
                btnMute.setText("\uD83D\uDD0A");
            }
        });

        tblSongs.setItems(allSongs);
        lblSongCount.setText(allSongs.size() + "songs");

        txtFilter.textProperty().addListener((obs, oldText, newText) -> {
            applyFilter(newText);
        });

        lstPlaylistSongs.setOnMouseClicked(e -> {
            preferPlaylistList = true;
            if(e.getClickCount() == 2){
                playFrom(playlistSongs, lstPlaylistSongs.getSelectionModel().getSelectedIndex());
            }
        });

        tblSongs.setOnMouseClicked(e -> {
            preferPlaylistList = false;
            if(e.getClickCount() == 2) {
                playFrom(tblSongs.getItems(), tblSongs.getSelectionModel().getSelectedIndex());
            }
        });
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
        try{
            mediaManager.playSong(song, volumeSlider.getValue(), () -> onNextClicked(null));
            bindPlayerToGUI();
            lblTitle.setText(song.getTitle());
            lblArtist.setText(song.getArtist());
        } catch (MediaPlayerException mpe){
            Logger.getLogger(MyTunesController.class.getName()).log(Level.SEVERE, null, mpe);
            Alert alert = new Alert
                    (Alert.AlertType.ERROR, song.getFilePath() + String.format("%n") + mpe.getMessage()) {
            };
            alert.show();
        }

    }


    private void bindPlayerToGUI() {
        // Binds the currentTimeProperty to a StringProperty on the label
        // The computeValue() calculates minutes and seconds from the
        // CurrentTimeProperty, which is a javafx Duration type.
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
                        Duration currentTime = player.getCurrentTime();
                        if (currentTime == null || currentTime.isUnknown()) {
                            return "00:00";
                        }
                        int totalSeconds = (int) Math.floor(currentTime.toSeconds());
                        int minutes = totalSeconds / 60;
                        int seconds = totalSeconds % 60;

                        return String.format("%02d:%02d", minutes, seconds);

                    }
                }
        );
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
        if(queue.isEmpty()) return;
        playFrom(queue, (queueIndex -1 + queue.size()) % queue.size());
    }



    public void onNextClicked(ActionEvent actionEvent) {
        if(queue.isEmpty()) return;
        playFrom(queue, (queueIndex +1 ) % queue.size());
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
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("New Playlist");
            dialog.setHeaderText("Enter playlist name:");

            dialog.showAndWait().ifPresent(name -> {
                if(!name.trim().isEmpty()){
                    Playlist newPlaylist = null;
                    try {
                        newPlaylist = playlistManager.createPlaylist(name.trim());
                    } catch (MediaPlayerException e) {
                        throw new RuntimeException(e);
                    }
                    allPlaylists.add(newPlaylist);
                }

            });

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
    }

    public void onEditPlaylistClicked(ActionEvent actionEvent) {
    }

    public void onEditSongClicked(ActionEvent actionEvent) {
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

    public void onDeleteSongClicked(ActionEvent actionEvent) {
        Song selectedSong = tblSongs.getSelectionModel().getSelectedItem();
        if(selectedSong == null){
            return; //nothing selected
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete the song?");
        Optional<ButtonType> result = confirm.showAndWait();
        if(result.isPresent() && result.get() == ButtonType.OK) {
            try{
                sm.deleteSong(selectedSong);

                //stops the current audio and clears the title and artist if the deleted song was playing
                if(selectedSong.equals(currentSong)){
                    mediaManager.stopAndDispose();
                    currentSong = null;
                    btnPlay.setText("▶");
                    lblTitle.setText("");
                    lblArtist.setText("");

                }
                allSongs.remove(selectedSong);
                lblSongCount.setText(allSongs.size() + "songs");
            } catch (MediaPlayerException e){
                Logger.getLogger(MyTunesController.class.getName()).log(Level.SEVERE, null, e);
                Alert alert = new Alert
                        (Alert.AlertType.ERROR, " Could not delete song " + e.getMessage());
                alert.show();
            }
        }
    }

    public void onPlayClicked(ActionEvent actionEvent) {
        MediaPlayer.Status status = mediaManager.getStatus();
        if(status == MediaPlayer.Status.PLAYING){
            mediaManager.pause();
            btnPlay.setText("▶");
            return;
        }
        if(status == MediaPlayer.Status.PAUSED){
            mediaManager.resume();
            btnPlay.setText("⏸");
            return;
        }
        if(preferPlaylistList && lstPlaylistSongs.getSelectionModel().getSelectedIndex() >=0 ) {
            playFrom(playlistSongs, lstPlaylistSongs.getSelectionModel().getSelectedIndex());
        } else if( !tblSongs.getItems().isEmpty()) {
            playFrom(tblSongs.getItems(), Math.max(tblSongs.getSelectionModel().getSelectedIndex(), 0 ));
        }

    }

    public void onCancelPlaylistClicked(ActionEvent actionEvent) {
    }

    public void onSavePlaylistClicked(ActionEvent actionEvent) {
    }

    public void onCancelSongClicked(ActionEvent actionEvent) {
    }

    public void onSaveSongClicked(ActionEvent actionEvent) {
    }

    public void onChooseClicked(ActionEvent actionEvent) {
    }

    public void onAddSongToPlaylistClicked(ActionEvent actionEvent) {
            Playlist selectedPlaylist = tblPlaylist.getSelectionModel().getSelectedItem();
            Song selectedSong = tblSongs.getSelectionModel().getSelectedItem();

            if (selectedPlaylist == null || selectedSong == null) return;

            try {
                playlistManager.addSongToPlaylist(selectedPlaylist, selectedSong);
                playlistSongs.add(selectedSong);
                tblPlaylist.refresh();
            } catch (MediaPlayerException e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
            }
        }

    }





