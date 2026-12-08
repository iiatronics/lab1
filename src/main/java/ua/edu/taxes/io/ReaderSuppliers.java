package ua.edu.taxes.io;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReaderSuppliers {
    private ReaderSuppliers() {
    }

    public static ReaderSupplier file(Path path) {
        return () -> Files.newBufferedReader(path, StandardCharsets.UTF_8);
    }

    public static ReaderSupplier classpath(String resourceName) {
        return () -> {
            InputStream stream = ReaderSuppliers.class.getClassLoader()
                    .getResourceAsStream(resourceName);
            if (stream == null) {
                throw new FileNotFoundException("Resource not found: " + resourceName);
            }
            return new InputStreamReader(stream, StandardCharsets.UTF_8);
        };
    }

    public static ReaderSupplier text(String text) {
        return () -> new StringReader(text);
    }
}
