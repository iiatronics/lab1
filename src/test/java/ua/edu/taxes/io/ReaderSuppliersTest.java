package ua.edu.taxes.io;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ReaderSuppliersTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void readsText() throws IOException {
        assertEquals("привіт", firstLine(ReaderSuppliers.text("привіт\nсвіт")));
    }

    @Test
    public void readsFileInUtf8() throws IOException {
        Path file = folder.newFile("data.txt").toPath();
        Files.write(file, "Київ".getBytes(StandardCharsets.UTF_8));

        assertEquals("Київ", firstLine(ReaderSuppliers.file(file)));
    }

    @Test
    public void readsClasspathResource() throws IOException {
        assertEquals("перший рядок", firstLine(ReaderSuppliers.classpath("sample.txt")));
    }

    @Test
    public void failsWhenClasspathResourceIsAbsent() {
        assertThrows(FileNotFoundException.class,
                () -> ReaderSuppliers.classpath("no-such-file.txt").open());
    }

    private String firstLine(ReaderSupplier supplier) throws IOException {
        try (BufferedReader reader = new BufferedReader(supplier.open())) {
            return reader.readLine();
        }
    }
}
