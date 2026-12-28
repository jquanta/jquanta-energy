package jquanta.energy;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/// Reads the files with data for the other classes of this library. A file is in the folder src/main/resources of your project.
/// Empty lines and lines that start with # are skipped.
public final class Resources {

    private Resources() {
    }

    /// All lines, without the spaces around them.
    ///
    /// @param file such as "/data/europe/ember/2026-05-01.csv"
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<String> lines(String file) {
        try (InputStream stream = Resources.class.getResourceAsStream(file)) {
            if (stream == null) {
                throw new IllegalArgumentException("There is no file " + file + " in src/main/resources.");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::strip)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#")).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The parts of every line, with commas between them. Not every line needs to have the same number of parts.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<String[]> parts(String file) {
        return lines(file).stream().map(line -> line.split(",\\s*")).toList();
    }

    /// The numbers in a line, from this part on.
    public static double[] numbers(String[] parts, int from) {
        return Arrays.stream(parts, from, parts.length).mapToDouble(Double::parseDouble).toArray();
    }
}
