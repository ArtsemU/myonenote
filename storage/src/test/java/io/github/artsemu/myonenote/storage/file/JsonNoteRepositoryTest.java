package io.github.artsemu.myonenote.storage.file;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.artsemu.myonenote.core.model.NoteColor;
import io.github.artsemu.myonenote.core.model.Page;
import io.github.artsemu.myonenote.core.model.Section;
import io.github.artsemu.myonenote.core.repository.SectionWithPages;
import io.github.artsemu.myonenote.core.repository.StorageException;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class JsonNoteRepositoryTest {

    private static final String VALID = """
            {
              "schemaVersion" : 1,
              "sections" : [ {
                "id" : "s1",
                "name" : "Work",
                "color" : "SKY",
                "pages" : [ {
                  "id" : "p1",
                  "color" : null,
                  "text" : "one"
                }, {
                  "id" : "p2",
                  "color" : "LIME",
                  "text" : "two"
                } ]
              } ]
            }""";
    private static final List<SectionWithPages> VALID_SECTIONS = List.of(new SectionWithPages(
            new Section("s1", "Work", NoteColor.SKY),
            List.of(new Page("p1", "one"), new Page("p2", "two", NoteColor.LIME))));

    @TempDir
    private Path folder;
    private Path file;

    @BeforeEach
    void setFile() {
        file = folder.resolve("notes.json");
    }

    @Test
    void uc11_loadedDataIsExactlyTheSavedDataInTheSameOrder() {
        List<SectionWithPages> sections = List.of(
                new SectionWithPages(new Section("s3", "Работа \uD83D\uDCD3", NoteColor.TEAL), List.of(
                        new Page("p9", "Привет, мир\nёЁ «кавычки» \uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67", NoteColor.PINK),
                        new Page("p1", "unix\nwindows\r\nold mac\rend\r\n"),
                        new Page("p5", ""),
                        new Page("p4", " \t \"quotes\" \\ \u0000 \u2028 \n\n", NoteColor.TEAL))),
                new SectionWithPages(new Section("s1", "Empty", NoteColor.RED), List.of()),
                new SectionWithPages(new Section("s2", "Empty", NoteColor.LIME), List.of(new Page("p2", "text"))));

        repository().save(sections);

        assertEquals(sections, repository().load());
    }

    @Test
    void uc1_noFileAndNoFolderIsEmptyDataAndCreatesNothing() throws IOException {
        file = folder.resolve("data").resolve("notes.json");

        assertEquals(List.of(), repository().load());

        assertEquals(List.of(), filesIn(folder));
    }

    @Test
    void savingCreatesTheMissingFolder() {
        file = folder.resolve("data").resolve("notes.json");

        repository().save(VALID_SECTIONS);

        assertEquals(VALID_SECTIONS, repository().load());
    }

    @Test
    void uc9_savingReplacesEverythingSavedBeforeAndLeavesNoOtherFiles() throws IOException {
        repository().save(VALID_SECTIONS);

        repository().save(List.of());

        assertEquals(List.of(), repository().load());
        assertEquals(List.of(file), filesIn(folder));
    }

    @Test
    void savedFileHasTheDocumentedFormat() throws IOException {
        repository().save(VALID_SECTIONS);

        assertEquals(VALID, Files.readString(file).replace("\r\n", "\n"));
    }

    @Test
    void documentedFormatIsLoaded() throws IOException {
        Files.writeString(file, VALID);

        assertEquals(VALID_SECTIONS, repository().load());
    }

    @Test
    void uc1_dataFarAboveTheLimitsIsLoadedWhole() {
        List<SectionWithPages> sections = new ArrayList<>();
        for (int s = 1; s <= 20; s++) {
            List<Page> pages = new ArrayList<>();
            for (int p = 1; p <= 50; p++) {
                pages.add(new Page("p" + s + "-" + p, "text " + p));
            }
            sections.add(new SectionWithPages(new Section("s" + s, "a".repeat(200), NoteColor.RED), pages));
        }

        repository().save(sections);

        assertEquals(sections, repository().load());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null", "[]", "not json", "{", "{}"})
    void uc1_fileWithoutNotesIsAnErrorAndIsNotChanged(String content) throws IOException {
        assertUnreadable(content, "");
    }

    @Test
    void uc1_cutFileIsAnErrorAndIsNotChanged() throws IOException {
        assertUnreadable(VALID.substring(0, VALID.length() / 2), "");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "2", "\"1\"", "1.0", "null"})
    void uc1_unknownSchemaVersionIsAnErrorAndTheFileIsNotChanged(String version) throws IOException {
        String newer = VALID.replace("\"schemaVersion\" : 1", "\"newField\" : 5, \"schemaVersion\" : " + version);

        assertUnreadable(newer, "schemaVersion must be 1, but was " + version);
    }

    /** Each row replaces the first text with the second one in a valid file. */
    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '`', value = {
            "\"id\" : \"s1\"     | \"id\" : null       | Section id is required",
            "\"id\" : \"s1\",    | ``                  | id",
            "\"name\" : \"Work\" | \"name\" : \" \"    | Section name must not be empty",
            "\"name\" : \"Work\" | \"name\" : 5        | String",
            "\"SKY\"             | null                | Section color is required",
            "\"SKY\"             | \"BLACK\"           | BLACK",
            "\"SKY\"             | \"\"                | NoteColor",
            "\"SKY\"             | 1                   | NoteColor",
            "\"LIME\"            | \"lime\"            | lime",
            "\"color\" : null,   | ``                  | color",
            "\"id\" : \"p1\"     | \"id\" : \"\"       | Page id is required",
            "\"id\" : \"p2\"     | \"id\" : \"p1\"     | Two pages have the same id p1",
            "\"text\" : \"one\"  | \"text\" : null     | Page text is required",
            "\"text\" : \"one\"  | \"text\" : true     | String",
            "\"text\" : \"one\"  | \"text\" : \"one\", \"text\" : \"1\" | text",
            "\"text\" : \"one\"  | \"text\" : \"one\", \"extra\" : 1    | extra",
            "\"sections\"        | \"section\"         | section",
            "\"pages\" : [       | \"pages\" : [ null, | pages",
    })
    void uc1_invalidDataIsAnErrorAndTheFileIsNotChanged(String valid, String invalid, String reason)
            throws IOException {
        assertTrue(VALID.contains(valid), valid);

        assertUnreadable(VALID.replace(valid, invalid), reason);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"schemaVersion\":1,\"sections\":null}",
            "{\"schemaVersion\":1,\"sections\":[null]}",
            "{\"schemaVersion\":1,\"sections\":[{\"id\":\"s1\",\"name\":\"Work\",\"color\":\"RED\",\"pages\":null}]}",
            "{\"schemaVersion\":1,\"sections\":[]} extra"})
    void uc1_missingListOrExtraContentIsAnErrorAndTheFileIsNotChanged(String content) throws IOException {
        assertUnreadable(content, "");
    }

    @Test
    void uc1_twoSectionsWithTheSameIdAreAnErrorAndTheFileIsNotChanged() throws IOException {
        String section = "{\"id\":\"s1\",\"name\":\"Work\",\"color\":\"RED\",\"pages\":[]}";

        assertUnreadable("{\"schemaVersion\":1,\"sections\":[" + section + "," + section + "]}",
                "Two sections have the same id s1");
    }

    @Test
    void uc1_textInAnotherEncodingIsAnErrorAndTheFileIsNotChanged() throws IOException {
        byte[] content = VALID.replace("one", "\u00E9\u00E8 ").getBytes(StandardCharsets.ISO_8859_1);

        assertUnreadable(content, "UTF-8");
    }

    @Test
    void uc1_unreadablePathIsAnError() throws IOException {
        Files.createDirectory(file);

        assertThrows(StorageException.class, () -> repository().load());
    }

    @Test
    void uc12_ifTheTemporaryFileCannotBeWrittenTheOldFileStaysWhole() throws IOException {
        repository().save(VALID_SECTIONS);
        byte[] before = Files.readAllBytes(file);
        // A folder that is not empty in place of the temporary file.
        Files.createDirectories(folder.resolve("notes.json.tmp").resolve("busy"));

        assertSavingFails();

        assertArrayEquals(before, Files.readAllBytes(file));
    }

    /** Windows does not replace a file that another program keeps open this way. */
    @Test
    @EnabledOnOs(OS.WINDOWS)
    void uc12_ifTheFileCannotBeReplacedItStaysWholeAndTheNextSaveWorks() throws IOException {
        repository().save(VALID_SECTIONS);
        byte[] before = Files.readAllBytes(file);

        try (RandomAccessFile busy = new RandomAccessFile(file.toFile(), "r")) {
            assertSavingFails();
        }

        assertArrayEquals(before, Files.readAllBytes(file));
        assertEquals(List.of(file), filesIn(folder));
        repository().save(List.of());
        assertEquals(List.of(), repository().load());
    }

    @Test
    void temporaryFileLeftByAKilledApplicationIsIgnoredAndReplaced() throws IOException {
        repository().save(VALID_SECTIONS);
        Files.writeString(folder.resolve("notes.json.tmp"), "{ \"schemaVer" + "x".repeat(5000));

        assertEquals(VALID_SECTIONS, repository().load());
        repository().save(List.of());

        assertEquals(List.of(), repository().load());
        assertEquals(List.of(file), filesIn(folder));
    }

    /** Half of an emoji is not valid text. It must not be silently replaced with something else. */
    @ParameterizedTest
    @ValueSource(ints = {0xD83D, 0xDCD3})
    void uc12_halfOfAnEmojiIsKeptOrRefusedButNeverChanged(int half) throws IOException {
        repository().save(VALID_SECTIONS);
        byte[] before = Files.readAllBytes(file);
        List<SectionWithPages> sections = List.of(new SectionWithPages(
                new Section("s1", "Work", NoteColor.RED), List.of(new Page("p1", "a" + (char) half + "b"))));

        try {
            repository().save(sections);
        } catch (StorageException e) {
            assertArrayEquals(before, Files.readAllBytes(file));
            return;
        }

        assertEquals(sections, repository().load());
    }

    /** A new instance each time, as after a restart. */
    private JsonNoteRepository repository() {
        return new JsonNoteRepository(file);
    }

    private void assertSavingFails() {
        var error = assertThrows(StorageException.class, () -> repository().save(List.of()));
        assertTrue(error.getMessage().startsWith("Notes file " + file + " cannot be written: "), error.getMessage());
    }

    private void assertUnreadable(String content, String reason) throws IOException {
        assertUnreadable(content.getBytes(StandardCharsets.UTF_8), reason);
    }

    private void assertUnreadable(byte[] content, String reason) throws IOException {
        Files.write(file, content);

        var error = assertThrows(StorageException.class, () -> repository().load());

        String start = "Notes file " + file + " cannot be read: ";
        assertTrue(error.getMessage().startsWith(start), error.getMessage());
        String actualReason = error.getMessage().substring(start.length());
        assertFalse(actualReason.isBlank());
        assertTrue(actualReason.contains(reason), actualReason);
        assertArrayEquals(content, Files.readAllBytes(file));
        assertEquals(List.of(file), filesIn(folder));
    }

    private static List<Path> filesIn(Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.toList();
        }
    }
}
