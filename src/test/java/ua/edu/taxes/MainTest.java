package ua.edu.taxes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class MainTest {
    private static final String ENCODING = "UTF-8";

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private ByteArrayOutputStream buffer;
    private PrintStream out;

    @Before
    public void setUp() throws IOException {
        buffer = new ByteArrayOutputStream();
        out = new PrintStream(buffer, true, ENCODING);
    }

    @Test
    public void printsReportFromBundledData() throws IOException {
        int exitCode = Main.run(new String[0], out);

        String text = buffer.toString(ENCODING);
        assertEquals(Main.EXIT_OK, exitCode);
        assertTrue(text.contains("ПОДАТКОВИЙ ЗВІТ ЗА РІК"));
        assertTrue(text.contains("Загальна сума податків: 207407.52 грн"));
    }

    @Test
    public void printsReportFromGivenFiles() throws IOException {
        Path settings = write("tax.properties", String.join("\n",
                "tax.income.rate=0.10",
                "tax.income.reduced.rate=0.05",
                "tax.military.rate=0.01",
                "benefit.child.annual=0",
                "aid.exempt.limit=0"));
        Path taxpayer = write("taxpayer.properties", "taxpayer.name=Іван Франко");
        Path incomes = write("incomes.csv", "ROYALTY;Збірка поезій;1000");

        int exitCode = Main.run(new String[] {
                settings.toString(), taxpayer.toString(), incomes.toString()}, out);

        String text = buffer.toString(ENCODING);
        assertEquals(Main.EXIT_OK, exitCode);
        assertTrue(text.contains("Платник податків: Іван Франко"));
        assertTrue(text.contains("Загальна сума податків: 110.00 грн"));
    }

    @Test
    public void reportsInvalidData() throws IOException {
        Path settings = write("tax.properties", "tax.income.rate=0.10");
        Path taxpayer = write("taxpayer.properties", "taxpayer.name=Іван Франко");
        Path incomes = write("incomes.csv", "ROYALTY;Збірка поезій;1000");

        int exitCode = Main.run(new String[] {
                settings.toString(), taxpayer.toString(), incomes.toString()}, out);

        assertEquals(Main.EXIT_ERROR, exitCode);
        assertTrue(buffer.toString(ENCODING).contains("Помилка у вхідних даних"));
    }

    @Test
    public void reportsMissingFile() throws IOException {
        int exitCode = Main.run(new String[] {"no.properties", "no.properties", "no.csv"}, out);

        assertEquals(Main.EXIT_ERROR, exitCode);
        assertTrue(buffer.toString(ENCODING).contains("Помилка у вхідних даних"));
    }

    @Test
    public void printsUsageForWrongNumberOfArguments() throws IOException {
        int exitCode = Main.run(new String[] {"only-one.properties"}, out);

        assertEquals(Main.EXIT_ERROR, exitCode);
        assertTrue(buffer.toString(ENCODING).contains("Використання"));
    }

    private Path write(String name, String content) throws IOException {
        Path file = folder.newFile(name).toPath();
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
        return file;
    }
}
