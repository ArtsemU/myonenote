package io.github.artsemu.myonenote.storage.file;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystemException;

/** The reason of a file error for the user, without the paths where possible: the message names the file itself. */
final class ErrorReason {

    private ErrorReason() {
    }

    static String of(IOException e) {
        if (e instanceof AccessDeniedException) {
            return "access denied";
        }
        if (e instanceof FileAlreadyExistsException) {
            return "there is a file with this name";
        }
        if (e instanceof FileSystemException problem && problem.getReason() != null) {
            return problem.getReason().strip();
        }
        return e.toString();
    }
}
