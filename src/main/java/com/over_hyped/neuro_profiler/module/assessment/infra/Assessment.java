package com.over_hyped.neuro_profiler.module.assessment.infra;

import com.over_hyped.neuro_profiler.core.infra.repository.BaseBean;

public class Assessment extends BaseBean {

    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
