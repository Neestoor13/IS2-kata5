package software.ulpgc.kata5.application;

import software.ulpgc.kata5.model.Movie;
import software.ulpgc.kata5.tasks.HistogramBuilder;
import software.ulpgc.kata5.viewmodel.Histogram;

import java.io.File;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.stream.Stream;

public class MainDb {
    private static File database = new File("movies.db");

    static void main(String[] args) throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath());
        connection.setAutoCommit(false);
        new DatabaseRecorder(connection).put(new RemoteStore(Deserializer::fromTsv).movies());
        Stream<Movie> movies = new RemoteStore(Deserializer::fromTsv).movies()
                .filter(m -> m.year() > 1900)
                .filter(m -> m.year() < 2025)
                .limit(10_000);
        Histogram histogram = HistogramBuilder.with(movies)
                .title("Movies per year")
                .x("Year")
                .y("Frequency")
                .legend("Movies")
                .build(Movie::year);
        MainFrame.create().
                display(histogram)
                .setVisible(true);
    }

}
