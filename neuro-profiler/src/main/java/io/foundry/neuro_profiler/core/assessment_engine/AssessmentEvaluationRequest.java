package io.foundry.neuro_profiler.core.assessment_engine;

import io.foundry.neuro_profiler.domain.response.model.Response;
import java.time.Instant;
import java.util.List;

/**
 * Request to evaluate an assessment
 */
public class AssessmentEvaluationRequest {
	private final String assessmentId;
	private final String participantName;
	private final String participantEmail;
	private final List<Response> responses;
	private final Instant startTime;
	private final Instant endTime;

	public AssessmentEvaluationRequest(
			String assessmentId,
			String participantName,
			String participantEmail,
			List<Response> responses,
			Instant startTime,
			Instant endTime) {
		this.assessmentId = assessmentId;
		this.participantName = participantName;
		this.participantEmail = participantEmail;
		this.responses = responses;
		this.startTime = startTime;
		this.endTime = endTime;
	}

	public String getAssessmentId() {
		return assessmentId;
	}

	public String getParticipantName() {
		return participantName;
	}

	public String getParticipantEmail() {
		return participantEmail;
	}

	public List<Response> getResponses() {
		return responses;
	}

	public Instant getStartTime() {
		return startTime;
	}

	public Instant getEndTime() {
		return endTime;
	}
}
