package io.foundry.neuro_profiler.domain.assessment.client.service;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.assessment.model.Assessment;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface AssessmentService {

    Assessment create(Assessment assessment);

    Assessment findById(String id);

    Map<String, Assessment> findByIds(Collection<String> id);

    List<Assessment> find(MatchQuery query);

    Assessment update(String id, Assessment assessment);

    Assessment update(String id, Update update);

    long updateByQuery(MatchQuery query, Update update);

    boolean delete(String id);

    long deleteByQuery(MatchQuery query);
}
