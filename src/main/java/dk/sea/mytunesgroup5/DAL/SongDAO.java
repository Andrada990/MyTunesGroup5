package dk.sea.mytunesgroup5.DAL;

import dk.sea.mytunesgroup5.BE.Song;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SongDAO {
    private final DataBaseConnect dbc = new DataBaseConnect();
    public List<Song> loadAll() throws MediaPlayerException {
        List<Song> songs = new ArrayList();
        String sql = "SELECT * FROM Song";

        try(Connection con = dbc.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);) {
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
            throw new MediaPlayerException("Problems with loading from database",e);
        }
        return songs;
    }


}
