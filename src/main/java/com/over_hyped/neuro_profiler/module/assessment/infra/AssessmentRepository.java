package com.over_hyped.neuro_profiler.module.assessment.infra;

import com.over_hyped.neuro_profiler.core.infra.mongo.Repository;
import com.over_hyped.neuro_profiler.core.infra.props.ConfigProperties;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class AssessmentRepository extends Repository<Assessment> {

    @Inject
    public AssessmentRepository(ConfigProperties configProperties) {
        super(configProperties);
    }

    @Override
    public Class<Assessment> collectionClass() {
        return Assessment.class;
    }
}