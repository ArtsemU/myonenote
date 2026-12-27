package io.github.artsemu.myonenote.core.model;

/** A section rule is broken: the name is empty or the color is invalid. The message says which one. */
public class InvalidSectionException extends RuntimeException {

    public InvalidSectionException(String reason) {
        super(reason);
    }
}
