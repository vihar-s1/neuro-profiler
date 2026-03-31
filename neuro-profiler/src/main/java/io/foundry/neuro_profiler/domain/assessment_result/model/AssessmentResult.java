/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.domain.assessment_result.model;

import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Represents a completed or in-progress assessment session.
 * Stores the overall results and metadata for a single assessment attempt.
 * Note: Individual question responses are stored in the Response entity.
 */
@Entity
@Table(name = AssessmentResult.TABLE_NAME)
public class AssessmentResult extends BaseModel {

	public static final String TABLE_NAME = "assessment_result";
	public static final String ASSESSMENT_ID = "assessment_id";
	public static final String PARTICIPANT_NAME = "participant_name";
	public static final String PARTICIPANT_EMAIL = "participant_email";
	public static final String START_TIME = "start_time";
	public static final String END_TIME = "end_time";
	public static final String TOTAL_SCORE = "total_score";
	public static final String MAX_POSSIBLE_SCORE = "max_possible_score";
	public static final String INTERPRETATION = "interpretation";
	public static final String STATUS = "status";
	public static final String NOTES = "notes";

	/**
	 * Status of the assessment result
	 */
	public enum ResultStatus {
		IN_PROGRESS,    // Assessment started but not completed
		COMPLETED,      // Assessment finished successfully
		TIMEOUT,        // Assessment timed out
		ABANDONED       // Assessment was abandoned before completion
	}

	/**
	 * Reference to the assessment this result is for
	 */
	@Column(name = ASSESSMENT_ID, length = 255, nullable = false)
	private String assessmentId;

	/**
	 * Optional participant name (for anonymous assessments, this can be null or pseudonym)
	 */
	@Column(name = PARTICIPANT_NAME, length = 255)
	private String participantName;

	/**
	 * Optional participant email (for follow-up or record-keeping)
	 */
	@Column(name = PARTICIPANT_EMAIL, length = 255)
	private String participantEmail;

	/**
	 * When the assessment was started
	 */
	@Column(name = START_TIME, nullable = false)
	private Instant startTime;

	/**
	 * When the assessment was completed (null if in progress)
	 */
	@Column(name = END_TIME)
	private Instant endTime;

	/**
	 * Total score achieved in this assessment
	 */
	@Column(name = TOTAL_SCORE)
	private Integer totalScore;

	/**
	 * Maximum possible score for this assessment
	 */
	@Column(name = MAX_POSSIBLE_SCORE)
	private Integer maxPossibleScore;

	/**
	 * Interpretation of the results (e.g., "High likelihood of ADHD", "Low anxiety indicators")
	 */
	@Column(name = INTERPRETATION, length = 2048)
	private String interpretation;

	/**
	 * Status of this assessment result
	 */
	@Column(name = STATUS, length = 20, nullable = false)
	private String status = ResultStatus.IN_PROGRESS.name();

	/**
	 * Additional notes or observations
	 */
	@Column(name = NOTES, length = 2048)
	private String notes;

	public String getAssessmentId() {
		return assessmentId;
	}

	public void setAssessmentId(String assessmentId) {
		this.assessmentId = assessmentId;
	}

	public String getParticipantName() {
		return participantName;
	}

	public void setParticipantName(String participantName) {
		this.participantName = participantName;
	}

	public String getParticipantEmail() {
		return participantEmail;
	}

	public void setParticipantEmail(String participantEmail) {
		this.participantEmail = participantEmail;
	}

	public Instant getStartTime() {
		return startTime;
	}

	public void setStartTime(Instant startTime) {
		this.startTime = startTime;
	}

	public Instant getEndTime() {
		return endTime;
	}

	public void setEndTime(Instant endTime) {
		this.endTime = endTime;
	}

	public Integer getTotalScore() {
		return totalScore;
	}

	public void setTotalScore(Integer totalScore) {
		this.totalScore = totalScore;
	}

	public Integer getMaxPossibleScore() {
		return maxPossibleScore;
	}

	public void setMaxPossibleScore(Integer maxPossibleScore) {
		this.maxPossibleScore = maxPossibleScore;
	}

	public String getInterpretation() {
		return interpretation;
	}

	public void setInterpretation(String interpretation) {
		this.interpretation = interpretation;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}
}
