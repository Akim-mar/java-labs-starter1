package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {

    @TempDir
    Path tempDir;

    private final SampleFileLoader loader = new SampleFileLoader();

    private Path writeFile(String... dataLines) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(SampleFileLoader.HEADER);
        for (String line : dataLines) {
            lines.add(line);
        }
        Path file = tempDir.resolve("samples.csv");
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void loadsCorrectFile() throws IOException {
        Path file = writeFile("S-101;cat;camera-1;128;READY", "S-102;dog;camera-2;64;RAW");

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getSamples().size());
        DataSample first = result.getSamples().get(0);
        assertEquals("S-101", first.getId());
        assertEquals("cat", first.getLabel());
        assertEquals("camera-1", first.getSource());
        assertEquals(128, first.getFeatureCount());
        assertEquals(SampleStatus.READY, first.getStatus());
    }

    @Test
    void readsCyrillic() throws IOException {
        Path file = writeFile("S-201;кошка;камера-1;32;LABELED");

        LoadResult result = loader.load(file);

        assertEquals("кошка", result.getSamples().get(0).getLabel());
        assertEquals("камера-1", result.getSamples().get(0).getSource());
    }

    @Test
    void emptyFieldIsError() throws IOException {
        Path file = writeFile("S-301;;camera-1;10;READY");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("label", result.getErrors().get(0).getField());
    }

    @Test
    void wrongNumberIsError() throws IOException {
        Path file = writeFile("S-401;cat;camera-1;many;READY");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals("featureCount", result.getErrors().get(0).getField());
    }

    @Test
    void unknownStatusIsError() throws IOException {
        Path file = writeFile("S-501;cat;camera-1;10;DONE");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void wrongColumnCountIsError() throws IOException {
        Path file = writeFile("S-601;cat;camera-1;10");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals("line", result.getErrors().get(0).getField());
    }

    @Test
    void validAndInvalidLinesTogether() throws IOException {
        Path file = writeFile(
                "S-701;cat;camera-1;128;READY",
                "S-702;dog;camera-1;abc;READY",
                "S-703;bird;camera-2;16;UNKNOWN",
                "S-704;fox;camera-3;8;RAW");

        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertEquals("S-701", result.getSamples().get(0).getId());
        assertEquals("S-704", result.getSamples().get(1).getId());
        assertEquals(2, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals(4, result.getErrors().get(1).getLineNumber());
    }

    @Test
    void missingFileThrowsWithCause() {
        Path missing = tempDir.resolve("missing.csv");

        DataLoadingException e = assertThrows(DataLoadingException.class, () -> loader.load(missing));

        assertInstanceOf(NoSuchFileException.class, e.getCause());
    }

    @Test
    void wrongHeaderThrows() throws IOException {
        Path file = tempDir.resolve("bad.csv");
        Files.write(file, List.of("id;title;category;estimatedHours;status"), StandardCharsets.UTF_8);

        assertThrows(DataLoadingException.class, () -> loader.load(file));
    }
}
