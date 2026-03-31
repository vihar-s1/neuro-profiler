package io.foundry.neuro_profiler.domain.assessment.model;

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
