package dk.sea.mytunesgroup5.DAL;

import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SongDAO {
    private final DataBaseConnect dbc = new DataBaseConnect();

    public List<Song> loadAll() throws MediaPlayerException {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT * FROM Song";

        try (Connection con = dbc.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("Id");
                String title = rs.getString("Title");
                String artist = rs.getString("Artist");
                String category = rs.getString("Category");
                String duration = rs.getString("Duration");
                String filePath = rs.getString("FilePath");
                songs.add(new Song(id, title, artist, category, duration, filePath));
            }
        } catch (SQLException e) {
            throw new MediaPlayerException("Problems with loading from database", e);
        }
        return songs;
    }

    public void deleteSong(Song selectedSong) throws MediaPlayerException {
        String deleteSong = " DELETE FROM Song WHERE Id = ?";
        String deleteLinks = " DELETE FROM PlaylistSong WHERE SongId = ?";

        try (Connection conn = dbc.getConnection()){
            conn.setAutoCommit(false);
            try(PreparedStatement linkStmt = conn.prepareStatement(deleteLinks);
                PreparedStatement songStmt = conn.prepareStatement(deleteSong)) {

                linkStmt.setInt(1, selectedSong.getId());
                linkStmt.executeUpdate();

                songStmt.setInt(1, selectedSong.getId());
                songStmt.executeUpdate();

                conn.commit();   // save both deletes
            } catch(SQLException e){
                conn.rollback();   // undo everything if one of them fails
                throw e;
            }

        } catch (SQLException e) {
            throw new MediaPlayerException("Could not delete song from database");
        }
    }

    public Song createSong(String title, String artist, String category, String duration, String filePath) throws MediaPlayerException {
        String sql = "INSERT INTO Song ( Title, Artist, Category, Duration, FilePath) VALUES (?, ?, ?, ?, ?);";
        try (Connection conn = dbc.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, title);
            stmt.setString(2, artist);
            stmt.setString(3, category);
            stmt.setString(4, duration);
            stmt.setString(5, filePath);
            stmt.executeUpdate();

            try(ResultSet rs = stmt.getGeneratedKeys()){
                if(rs.next()){
                    return new Song(rs.getInt(1), title, artist, category, duration, filePath);
                }
            }
            throw new MediaPlayerException("Creating song failed");
        } catch (SQLException e) {
            throw new MediaPlayerException("Could not create new song", e);
        }
    }

    public void updateSong(Song song) throws MediaPlayerException{
        String sql = "UPDATE Song SET Title = ?, Artist = ?, Category = ?, Duration = ?, FilePath = ? WHERE Id = ?;";
        try(Connection conn = dbc.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1, song.getTitle());
            stmt.setString(2, song.getArtist());
            stmt.setString(3, song.getCategory());
            stmt.setString(4, song.getDuration());
            stmt.setString(5, song.getFilePath());
            stmt.setInt(6, song.getId());
            stmt.executeUpdate();
        } catch (SQLException e){
            throw new MediaPlayerException (" Could not update song", e);
        }
    }



}
