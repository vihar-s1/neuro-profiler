package io.foundry.neuro_profiler.module.assessment.infra;

import io.foundry.neuro_profiler.core.infra.models.BaseModel;

public class Assessment extends BaseModel {

    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
