package dk.sea.mytunesgroup5.BLL;

import dk.sea.mytunesgroup5.BE.Playlist;
import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.DAL.PlaylistDAO;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;

import java.util.List;

public class PlaylistManager {
    private final PlaylistDAO playlistDAO = new PlaylistDAO();

    public List<Playlist> getAllPlaylists() throws MediaPlayerException {
        return playlistDAO.loadAll();
    }

    public Playlist createPlaylist(String title) throws MediaPlayerException {
        if (title == null || title.trim().isEmpty()) {
            throw new MediaPlayerException("Playlist title can not be empty");
        } return playlistDAO.createPlaylist(title.trim());

    }

    public List<Song> getSongsForPlaylist(Playlist playlist) throws MediaPlayerException{
        public List<Song> getSongsForPlaylist(Playlist playlist) throws MediaPlayerException{
            List <Song> songs = playlistDAO.getSongsForPlaylist(playlist.getId());
            playlist.setSongs(songs);
            return songs;
        }
    }

    public void addSongToPlaylist(Playlist playlist, Song song) throws MediaPlayerException{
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
    }