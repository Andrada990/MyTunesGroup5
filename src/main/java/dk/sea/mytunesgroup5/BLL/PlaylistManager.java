package dk.sea.mytunesgroup5.BLL;

import dk.sea.mytunesgroup5.BE.Playlist;
import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.DAL.PlaylistDAO;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import dk.sea.mytunesgroup5.Util.TimeFormatter;

import java.util.ArrayList;
import java.util.List;

public class PlaylistManager {
    private final PlaylistDAO playlistDAO = new PlaylistDAO();

    public List<Playlist> getAllPlaylists() throws MediaPlayerException {
        List<Playlist> playlists = playlistDAO.loadAll();
        for (Playlist playlist : playlists) {
            playlist.setSongs(playlistDAO.getSongsForPlaylist(playlist.getId()));
        }
        return playlists;
    }

    public Playlist createPlaylist(String title) throws MediaPlayerException {
        if (title == null || title.trim().isEmpty()) {
            throw new MediaPlayerException("Playlist title can not be empty");
        } return playlistDAO.createPlaylist(title.trim());

    }

    public List<Song> getSongsForPlaylist(Playlist playlist) throws MediaPlayerException{
       List <Song> songs = playlistDAO.getSongsForPlaylist(playlist.getId());
       playlist.setSongs(songs);
       return songs;
    }

    public void addSongToPlaylist(Playlist playlist, Song song) throws MediaPlayerException{
        playlistDAO.addSongToPlaylist(playlist.getId(), song.getId());
        playlist.getSongs().add(song);
    }

    public void removeSongFromPlaylist(Playlist playlist, Song song) throws MediaPlayerException {
        playlistDAO.removeSongFromPlaylist(playlist.getId(), song.getId());
        playlist.getSongs().remove(song);
    }

    public void deletePlaylist(Playlist playlist) throws MediaPlayerException {
        playlistDAO.deletePlaylist(playlist.getId());
    }

    public void saveSongOrder(Playlist playlist, List<Song> songs) throws MediaPlayerException {
        playlistDAO.saveSongOrder(playlist.getId(), songs);
        playlist.setSongs(new ArrayList<>(songs));
    }

    public void renamePlaylist(Playlist playlist, String newName) throws MediaPlayerException {
        if(newName == null || newName.trim().isEmpty()) {
            throw new MediaPlayerException("Playlist title can not be empty");
        }
        playlistDAO.updatePlaylistName(playlist.getId(), newName.trim());
        playlist.setName(newName.trim());
    }

    public String getTotalTime(Playlist playlist) {
        int totalSeconds = 0;
        for (Song song : playlist.getSongs()) {
            totalSeconds += TimeFormatter.toSeconds(song.getDuration());
        }
        return TimeFormatter.format(totalSeconds);
    }
}

