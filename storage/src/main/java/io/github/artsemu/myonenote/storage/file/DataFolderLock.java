package io.github.artsemu.myonenote.storage.file;

import io.github.artsemu.myonenote.core.repository.StorageException;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

/**
 * Lets only one running application use a data folder.
 *
 * <p>The operating system holds the lock and frees it when the process ends in any way, also after a crash.
 * The lock file stays on the disk, but alone it means nothing.
 *
 * <p>Keep a reference while the lock is needed: Java closes a forgotten file, and that frees the lock.
 */
public final class DataFolderLock implements AutoCloseable {

    private static final String LOCK_FILE = ".lock";

    private final FileChannel channel;

    private DataFolderLock(FileChannel channel) {
        this.channel = channel;
    }

    /**
     * Takes the lock, creating the folder if needed.
     *
     * @return empty if the lock is already taken, usually by another running application
     * @throws StorageException if the lock cannot be created for another reason
     */
    public static Optional<DataFolderLock> tryTake(Path folder) {
        Path absolute = folder.toAbsolutePath();
        try {
            Files.createDirectories(absolute);
            FileChannel channel = FileChannel.open(absolute.resolve(LOCK_FILE),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            boolean taken = false;
            try {
                taken = channel.tryLock() != null;
            } catch (OverlappingFileLockException e) {
                // This same process already holds the lock: it is not free.
            } finally {
                if (!taken) {
                    channel.close();
                }
            }
            return taken ? Optional.of(new DataFolderLock(channel)) : Optional.empty();
        } catch (IOException e) {
            throw new StorageException(
                    "Data folder " + absolute + " cannot be locked: " + ErrorReason.of(e), e);
        }
    }

    /** Frees the lock. The end of the process does the same. */
    @Override
    public void close() throws IOException {
        channel.close();
    }
}
