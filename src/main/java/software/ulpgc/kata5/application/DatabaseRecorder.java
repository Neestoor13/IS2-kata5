package software.ulpgc.kata5.application;

import software.ulpgc.kata5.io.Recorder;
import software.ulpgc.kata5.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.stream.Stream;

public class DatabaseRecorder implements Recorder {
    private final Connection connection;
    private final PreparedStatement statement;
    public DatabaseRecorder(Connection connection) throws SQLException {
    this.connection = connection;
    createTableIfNotExists();
    this.statement = connection.prepareStatement("INSERT INTO movies (title, year, duration) VALUES (?, ?, ?)");
    }

    @Override
    public void put(Stream<Movie> movies) {
        try {
            movies.forEach(movie -> record(movie));
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void record(Movie movie) {
        try {
            write(movie);
            executeBatchIfRequired();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private int count = 0;
    private void executeBatchIfRequired() throws SQLException {
        if(++count % 10_000 == 0) statement.executeBatch();
    }

    private void write(Movie movie) throws SQLException {
        statement.setString(1, movie.title());
        statement.setInt(2, movie.year());
        statement.setInt(3, movie.duration());
        statement.addBatch();
    }

    private void createTableIfNotExists() throws SQLException {
        this.connection.createStatement().execute("CREATE TABLE IF NOT EXISTS movies (title TEXT, year INTEGER, duration INTEGER)");
    }
}
