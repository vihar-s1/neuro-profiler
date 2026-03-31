/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.domain.question.model;

import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Represents a question within a neurodivergence assessment.
 * Questions can be multiple choice, Likert scale, or text-based.
 */
@Entity
@Table(name = Question.TABLE_NAME)
public class Question extends BaseModel {

	public static final String TABLE_NAME = "question";
	public static final String ASSESSMENT_ID = "assessment_id";
	public static final String TEXT = "text";
	public static final String ORDER = "order_index";
	public static final String TYPE = "type";
	public static final String POINTS = "points";
	public static final String REQUIRED = "required";

	/**
	 * Question types for neurodivergence assessments
	 */
	public enum QuestionType {
		MULTIPLE_CHOICE,  // Single select from options
		MULTIPLE_SELECT,  // Multiple select from options
		LIKERT_SCALE,     // 1-5 or 1-7 scale
		YES_NO,           // Binary yes/no
		TEXT              // Free text response
	}

	/**
	 * Reference to the assessment this question belongs to
	 */
	@Column(name = ASSESSMENT_ID, length = 255, nullable = false)
	private String assessmentId;

	/**
	 * The question text displayed to the user
	 */
	@Column(name = TEXT, length = 2048, nullable = false)
	private String text;

	/**
	 * Order of this question within the assessment (1-indexed)
	 */
	@Column(name = ORDER, nullable = false)
	private Integer order;

	/**
	 * Type of question (determines how responses are captured)
	 */
	@Column(name = TYPE, length = 20, nullable = false)
	private String type = QuestionType.LIKERT_SCALE.name();

	/**
	 * Points/weight for this question (used in scoring)
	 */
	@Column(name = POINTS)
	private Integer points = 1;

	/**
	 * Whether this question is required to be answered
	 */
	@Column(name = REQUIRED, nullable = false)
	private boolean required = true;

	public String getAssessmentId() {
		return assessmentId;
	}

	public void setAssessmentId(String assessmentId) {
		this.assessmentId = assessmentId;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public Integer getOrder() {
		return order;
	}

	public void setOrder(Integer order) {
		this.order = order;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Integer getPoints() {
		return points;
	}

	public void setPoints(Integer points) {
		this.points = points;
	}

	public boolean isRequired() {
		return required;
	}

	public void setRequired(boolean required) {
		this.required = required;
	}
}
