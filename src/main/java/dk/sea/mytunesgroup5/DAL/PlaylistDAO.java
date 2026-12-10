package dk.sea.mytunesgroup5.DAL;

import dk.sea.mytunesgroup5.BE.Playlist;
import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlaylistDAO {
    private final DataBaseConnect dbConnector = new DataBaseConnect();
    public List<Playlist> loadAll() throws MediaPlayerException {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT Id, Name FROM Playlist";

        try(Connection conn = dbConnector.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)){
            while(rs.next()){
                Playlist playlist = new Playlist(rs.getInt("Id"), rs.getString("Name"));
                playlists.add(playlist);
            }
            return playlists;
        } catch (SQLException e){
            throw new MediaPlayerException ("Could not load playlist from database", e);
        }
    }

    public Playlist createPlaylist(String title) throws MediaPlayerException {
        String sql = "INSERT INTO Playlist(Name, TotalTime) VALUES (?, ?)";

        try(Connection conn = dbConnector.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){

            stmt.setString(1, title);
            stmt.setString(2, "00:00");
            stmt.executeUpdate();

            try(ResultSet rs = stmt.getGeneratedKeys()){
                if(rs.next()){
                    return new Playlist(rs.getInt(1), title);
                }
            }
            throw new MediaPlayerException("Creating playlist failed");
        } catch (SQLException e){
            throw new MediaPlayerException("Could not save the playlist to database", e);
        }
    }

    public void addSongToPlaylist(int playlistId, int songId) throws MediaPlayerException {
        // MAX(Position) is NULL when the playlist is empty. COALESCE replaces that NULL
        // with 0, so the first song gets position 1 and later songs get the highest position + 1.
        // The SELECT supplies the values for the new row, so the position can be calculated in the same statement.
        String sql = "INSERT INTO PlaylistSong (PlaylistId, SongId, Position) " +
                "SELECT ?, ?, COALESCE(MAX(Position), 0) + 1 FROM PlaylistSong WHERE PlaylistId = ?";

        // the try-with-resources block closes the connection and statement automatically
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, playlistId);
            stmt.setInt(2, songId);
            stmt.setInt(3, playlistId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new MediaPlayerException("Could not add song to playlist", e);
        }
    }

    public void saveSongOrder(int playlistId, List<Song> songs) throws MediaPlayerException {
        String deleteSql = "DELETE FROM PlaylistSong WHERE PlaylistId = ?";
        String insertSql = "INSERT INTO PlaylistSong (PlaylistId, SongId, Position) VALUES (?, ?, ?)";

        try(Connection conn = dbConnector.getConnection()) {
            conn.setAutoCommit(false);
            try(PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
                PreparedStatement insertStmt = conn.prepareStatement(insertSql)){
                deleteStmt.setInt(1, playlistId);
                deleteStmt.executeUpdate();

                for(int i = 0; i < songs.size(); i++){
                    insertStmt.setInt(1, playlistId);
                    insertStmt.setInt(2, songs.get(i).getId());
                    insertStmt.setInt(3, i + 1);
                    insertStmt.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e){
                conn.rollback();
                throw e;
            }
        } catch (SQLException e){
            throw new MediaPlayerException("Could not save the song order", e);
        }

    }

    public List<Song> getSongsForPlaylist(int playlistId) throws MediaPlayerException {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT Song.* FROM Song JOIN PlaylistSong ON Song.Id = PlaylistSong.SongId " +
                "WHERE PlaylistSong.PlaylistId = ? ORDER BY PlaylistSong.Position";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, playlistId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Song song = new Song(
                        rs.getInt("Id"),
                        rs.getString("Title"),
                        rs.getString("Artist"),
                        rs.getString("Category"),
                        rs.getString("Duration"),
                        rs.getString("FilePath")
                );
                songs.add(song);
            }
            return songs;

        } catch (SQLException e) {
            throw new MediaPlayerException("Could not load songs for playlist", e);
        }
    }

    public void removeSongFromPlaylist(int playlistId, int songId) throws MediaPlayerException {
        String sql = " DELETE FROM PlaylistSong WHERE PlaylistId = ? AND SongId = ?";

        try(Connection conn = dbConnector.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, playlistId);
            stmt.setInt(2, songId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new MediaPlayerException (" Could not remove song from playlist", e);
        }

    }

    public void deletePlaylist(int playlistId) throws MediaPlayerException {
        String deleteLinks = "DELETE FROM PlaylistSong WHERE PlaylistId = ?";
        String deletePlaylist = "DELETE FROM Playlist WHERE Id = ?";

        try (Connection conn = dbConnector.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement linkStmt = conn.prepareStatement(deleteLinks);
                 PreparedStatement playlistStmt = conn.prepareStatement(deletePlaylist)) {

                linkStmt.setInt(1, playlistId);
                linkStmt.executeUpdate();

                playlistStmt.setInt(1, playlistId);
                playlistStmt.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new MediaPlayerException("Could not delete playlist", e);

        }
    }

        public void updatePlaylistName(int playlistId, String newName) throws MediaPlayerException {
            String sql = "UPDATE Playlist SET Name = ? WHERE Id = ?";

            try(Connection conn = dbConnector.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, newName);
                stmt.setInt(2, playlistId);
                stmt.executeUpdate();
            } catch (SQLException e) {
                throw new MediaPlayerException("Could not rename playlist", e);
            }
        }


}
