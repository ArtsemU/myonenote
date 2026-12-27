package io.github.artsemu.myonenote.core.repository;

/** The notes cannot be loaded or saved. The message names the file and the reason. */
public class StorageException extends RuntimeException {

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
