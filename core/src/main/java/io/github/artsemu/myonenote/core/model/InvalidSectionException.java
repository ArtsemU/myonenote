package io.github.artsemu.myonenote.core.model;

/** A section rule is broken: the name is empty. The message says why. */
public class InvalidSectionException extends RuntimeException {

    public InvalidSectionException(String reason) {
        super(reason);
    }
}
