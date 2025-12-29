package software.ulpgc.kata5.application;

import software.ulpgc.kata5.model.Movie;

public class Deserializer {

    public static Movie fromTsv(String line) {
        return fromTsv(line.split("\t"));
    }

    private static Movie fromTsv(String[] split) {
        return new Movie(
                split[2],
                toInt(split[5]),
                toInt(split[7])
        );
    }

    private static int toInt(String str) {
        if(str.equals("\\N")) return -1;
        return Integer.parseInt(str);
    }
}
