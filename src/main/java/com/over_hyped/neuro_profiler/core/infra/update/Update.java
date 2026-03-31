package com.over_hyped.neuro_profiler.core.infra.update;

import com.over_hyped.neuro_profiler.core.infra.utils.CollectionUtils;
import jakarta.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class Update {
    private List<Operation> operations;

    public Update addOperation(Operation operation) {
        if (operation == null) {
            return this;
        }
        if (operations == null) {
            this.operations = new ArrayList<>();
        }
        this.operations.add(operation);
        return this;
    }

    public List<Operation> getOperations() {
        return operations;
    }

    public void setOperations(List<Operation> operations) {
        this.operations = operations;
    }

    public Update withOperations(List<Operation> operations) {
        this.operations = operations;
        return this;
    }

    public static @Nullable Update of(Operation... operations) {
        if (operations == null || operations.length == 0) {
            return null;
        }
        Update update = new Update();
        for (var operation : operations) {
            update.addOperation(operation);
        }
        return update;
    }

    public static boolean isEmpty(Update update) {
        return update == null || CollectionUtils.isEmpty(update.getOperations());
    }
}