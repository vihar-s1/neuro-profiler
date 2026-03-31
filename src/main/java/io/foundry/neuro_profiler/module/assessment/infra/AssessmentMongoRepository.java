package io.foundry.neuro_profiler.module.assessment.infra;

import io.foundry.neuro_profiler.core.infra.mongo.MongoRepository;
import io.foundry.neuro_profiler.core.infra.props.ConfigProperties;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class AssessmentMongoRepository extends MongoRepository<Assessment> {

    @Inject
    public AssessmentMongoRepository(ConfigProperties configProperties) {
        super(configProperties);
    }

    @Override
    public Class<Assessment> collectionClass() {
        return Assessment.class;
    }
}