package dk.sea.mytunesgroup5.DAL;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import com.microsoft.sqlserver.jdbc.SQLServerException;
import dk.sea.mytunesgroup5.Util.MediaPlayerException;
import java.sql.Connection;

public class DataBaseConnect {
    private final SQLServerDataSource dataSource = new SQLServerDataSource();

    public DataBaseConnect() {
        dataSource.setServerName("10.176.111.34");
        dataSource.setPortNumber(1433);
        dataSource.setDatabaseName("MyTunes_Group5_International");
        dataSource.setUser("CS2026b_e_1");
        dataSource.setPassword("CS2026bE1#26");
        dataSource.setTrustServerCertificate(true);
    }

    public Connection getConnection() throws MediaPlayerException {
        try {
            return dataSource.getConnection();
        } catch (SQLServerException e) {
            throw new MediaPlayerException("Problem with the SQL server", e);
        }
    }

}
