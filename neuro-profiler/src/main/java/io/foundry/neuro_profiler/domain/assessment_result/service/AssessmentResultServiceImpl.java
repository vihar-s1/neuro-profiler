package io.foundry.neuro_profiler.domain.assessment_result.service;

import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.domain.assessment_result.client.service.AssessmentResultService;
import io.foundry.neuro_profiler.domain.assessment_result.model.AssessmentResult;
import io.foundry.neuro_profiler.domain.assessment_result.repository.AssessmentResultRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Singleton
public class AssessmentResultServiceImpl implements AssessmentResultService {

	private final AssessmentResultRepository repository;

	@Inject
	public AssessmentResultServiceImpl(AssessmentResultRepository repository) {
		this.repository = repository;
	}

	@Override
	public AssessmentResult create(AssessmentResult assessmentResult) {
		return repository.insert(assessmentResult) ? assessmentResult : null;
	}

	@Override
	public AssessmentResult findById(String id) {
		return repository.findById(id);
	}

	@Override
	public Map<String, AssessmentResult> findByIds(Collection<String> ids) {
		return repository.findByIds(ids);
	}

	@Override
	public List<AssessmentResult> find(MatchQuery query) {
		return repository.find(query);
	}

	@Override
	public List<AssessmentResult> findByAssessmentId(String assessmentId) {
		return repository.findByAssessmentId(assessmentId);
	}

	@Override
	public List<AssessmentResult> findByParticipantEmail(String email) {
		return repository.findByParticipantEmail(email);
	}

	@Override
	public List<AssessmentResult> findInProgress() {
		return repository.findInProgress();
	}

	@Override
	public AssessmentResult update(String id, AssessmentResult assessmentResult) {
		return repository.findAndReplace(id, assessmentResult, true);
	}

	@Override
	public AssessmentResult update(String id, Update update) {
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
