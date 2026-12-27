package io.github.artsemu.myonenote.core.service;

/** The operation breaks a rule and changed nothing. The message says why. */
public class OperationRefusedException extends RuntimeException {

    public OperationRefusedException(String reason) {
        super(reason);
    }

    public OperationRefusedException(String reason, Throwable cause) {
        super(reason, cause);
    }
}
