package io.github.artsemu.myonenote.storage.file;

import io.github.artsemu.myonenote.core.model.InvalidSectionException;
import io.github.artsemu.myonenote.core.repository.NoteRepository;
import io.github.artsemu.myonenote.core.repository.SectionWithPages;
import io.github.artsemu.myonenote.core.repository.StorageException;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.type.LogicalType;

/** Keeps all notes in one JSON file. */
public class JsonNoteRepository implements NoteRepository {

    /** Strict: whatever would be lost or changed by the next save is an error. */
    private static final JsonMapper MAPPER = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
            .withCoercionConfig(LogicalType.Textual, config -> config
                    .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail))
            .build();

    private final Path file;
    private final Path temporary;

    /** @param file the notes file. It and its folder may not exist yet */
    public JsonNoteRepository(Path file) {
        this.file = file.toAbsolutePath();
        this.temporary = this.file.resolveSibling(file.getFileName() + ".tmp");
    }

    @Override
    public List<SectionWithPages> load() {
        try {
            return parse(Files.readAllBytes(file));
        } catch (NoSuchFileException e) {
            return List.of();
        } catch (JsonProcessingException e) {
            throw cannotRead(e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw cannotRead(reason(e), e);
        } catch (InvalidSectionException | IllegalArgumentException e) {
            throw cannotRead(e.getMessage(), e);
        }
    }

    @Override
    public void save(List<SectionWithPages> sections) {
        try {
            // The whole content is ready before any file is touched.
            byte[] content = MAPPER.writeValueAsBytes(NotesFile.of(sections));
            Files.createDirectories(file.getParent());
            replaceFile(content);
        } catch (IOException e) {
            throw new StorageException("Notes file " + file + " cannot be written: " + reason(e), e);
        }
    }

    private static List<SectionWithPages> parse(byte[] content) throws IOException {
        // The version goes first: a newer file can have fields that are unknown here.
        JsonNode version = MAPPER.readTree(content).path("schemaVersion");
        if (!version.isInt() || version.intValue() != NotesFile.SCHEMA_VERSION) {
            throw new IllegalArgumentException("schemaVersion must be " + NotesFile.SCHEMA_VERSION
                    + ", but was " + (version.isMissingNode() ? "missing" : version));
        }
        return MAPPER.readValue(content, NotesFile.class).toSections();
    }

    /** At every moment the file is either the old one or the new one, and always whole. */
    private void replaceFile(byte[] content) throws IOException {
        try {
            // SYNC: the content is on the disk before it replaces the old file.
            Files.write(temporary, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE, StandardOpenOption.SYNC);
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanup) {
                e.addSuppressed(cleanup);
            }
            throw e;
        }
    }

    /** Without the paths where possible: the message already names the notes file. */
    private static String reason(IOException e) {
        if (e instanceof AccessDeniedException) {
            return "access denied";
        }
        if (e instanceof FileSystemException problem && problem.getReason() != null) {
            return problem.getReason().strip();
        }
        return e.toString();
    }

    private StorageException cannotRead(String reason, Exception cause) {
        return new StorageException("Notes file " + file + " cannot be read: " + reason, cause);
    }
}
