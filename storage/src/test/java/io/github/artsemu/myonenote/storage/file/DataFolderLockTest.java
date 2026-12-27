package io.github.artsemu.myonenote.storage.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.artsemu.myonenote.core.repository.StorageException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/** The lock is checked against a second Java process, as with two running applications. */
@Timeout(60)
class DataFolderLockTest {

    private static final String TAKEN = "taken by this process";
    private static final String REFUSED = "refused";

    @TempDir
    private Path folder;

    private final List<Process> processes = new ArrayList<>();

    @AfterEach
    void killProcesses() throws InterruptedException {
        for (Process process : processes) {
            kill(process);
        }
    }

    @Test
    void lockHeldByAnotherProcessIsRefusedAndIsFreeAgainAfterTheProcessIsKilled() throws Exception {
        Process other = start(folder);
        assertEquals(TAKEN, answerOf(other));
        assertTrue(DataFolderLock.tryTake(folder).isEmpty());
        assertTrue(DataFolderLock.tryTake(folder).isEmpty(), "a refused attempt must not free the lock");

        kill(other);

        assertTrue(Files.exists(folder.resolve(".lock")), "the lock file stays after a crash");
        assertFree(folder);
    }

    @Test
    void anotherProcessIsRefusedWhileThisOneHoldsTheLock() throws Exception {
        try (DataFolderLock lock = DataFolderLock.tryTake(folder).orElseThrow()) {
            assertEquals(REFUSED, answerOf(start(folder)));
        }

        assertEquals(TAKEN, answerOf(start(folder)));
    }

    @Test
    void lockFileAloneMeansNothing() throws IOException {
        Files.writeString(folder.resolve(".lock"), "left by a crash");

        assertFree(folder);
    }

    @Test
    void secondLockInTheSameProcessIsRefused() throws IOException {
        try (DataFolderLock lock = DataFolderLock.tryTake(folder).orElseThrow()) {
            assertTrue(DataFolderLock.tryTake(folder).isEmpty());
        }

        assertFree(folder);
    }

    @Test
    void differentFoldersDoNotBlockEachOther() throws Exception {
        assertEquals(TAKEN, answerOf(start(folder.resolve("first"))));

        assertFree(folder.resolve("second"));
    }

    @Test
    void missingFolderIsCreated() throws IOException {
        Path missing = folder.resolve("my notes").resolve("data");

        assertFree(missing);

        assertTrue(Files.isDirectory(missing));
    }

    @Test
    void fileInPlaceOfTheFolderIsAnErrorWithTheFolderAndTheReasonAndIsNotChanged() throws IOException {
        Path file = Files.writeString(folder.resolve("data"), "not a folder");

        var error = assertThrows(StorageException.class, () -> DataFolderLock.tryTake(file));

        assertEquals("Data folder " + file + " cannot be locked: there is a file with this name", error.getMessage());
        assertEquals("not a folder", Files.readString(file));
    }

    @Test
    void lockFileThatCannotBeOpenedIsAnErrorWithTheFolder() throws IOException {
        Files.createDirectory(folder.resolve(".lock"));

        var error = assertThrows(StorageException.class, () -> DataFolderLock.tryTake(folder));

        String start = "Data folder " + folder + " cannot be locked: ";
        assertTrue(error.getMessage().startsWith(start), error.getMessage());
        assertTrue(error.getMessage().length() > start.length(), error.getMessage());
    }

    private static void assertFree(Path folder) throws IOException {
        DataFolderLock.tryTake(folder).orElseThrow(() -> new AssertionError("the lock is taken")).close();
    }

    private Process start(Path folder) throws IOException {
        Process process = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"),
                SecondProcess.class.getName(), folder.toString())
                .redirectError(ProcessBuilder.Redirect.INHERIT)
                .start();
        processes.add(process);
        return process;
    }

    /** Waits until the process has tried to take the lock. */
    private static String answerOf(Process process) throws IOException {
        BufferedReader output = process.inputReader();
        return output.readLine();
    }

    private static void kill(Process process) throws InterruptedException {
        process.destroyForcibly().waitFor();
    }

    /** Tries to take the lock, tells the result and holds the lock until it is killed or the test process ends. */
    static class SecondProcess {

        public static void main(String[] args) throws IOException {
            var lock = DataFolderLock.tryTake(Path.of(args[0]));
            System.out.println(lock.isPresent() ? TAKEN : REFUSED);
            System.in.read();
            if (lock.isPresent()) {
                lock.get().close();
            }
        }
    }
}
