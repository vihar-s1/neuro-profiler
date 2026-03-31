package io.foundry.neuro_profiler.domain.assessment.service;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.assessment.client.service.AssessmentService;
import io.foundry.neuro_profiler.domain.assessment.model.Assessment;
import io.foundry.neuro_profiler.domain.assessment.repository.AssessmentRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Singleton
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository repository;

    @Inject
    public AssessmentServiceImpl(AssessmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Assessment create(Assessment assessment) {
        return repository.insert(assessment) ? assessment : null;
    }

    @Override
    public Assessment findById(String id) {
        return repository.findById(id);
    }

    @Override
    public Map<String, Assessment> findByIds(Collection<String> id) {
        return repository.findByIds(id);
    }

    @Override
    public List<Assessment> find(MatchQuery query) {
        return repository.find(query);
    }

    @Override
    public Assessment update(String id, Assessment assessment) {
        return repository.findAndReplace(id, assessment, true);
    }

    @Override
    public Assessment update(String id, Update update) {
        if (repository.updateOne(id, update)) {
            return repository.findById(id);
        }
        return null;
    }

    @Override
    public long updateByQuery(MatchQuery query, Update update) {
        return repository.updateMany(query, update);
    }

    @Override
    public boolean delete(String id) {
        return repository.deleteOne(id);
    }

    @Override
    public long deleteByQuery(MatchQuery query) {
        return repository.deleteMany(query);
    }
}
