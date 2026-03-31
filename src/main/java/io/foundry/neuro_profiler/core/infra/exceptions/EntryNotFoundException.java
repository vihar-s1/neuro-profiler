package io.foundry.neuro_profiler.core.infra.exceptions;

public class EntryNotFoundException extends InternalException {

    public EntryNotFoundException(String type, String id) {
        super(type + " with id: " + id + " not found", ErrorCode.ENTRY_NOT_FOUND);
    }

}
