/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.domain.answer_option.model;

import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Represents an answer option for a question in a neurodivergence assessment.
 * Used primarily for MULTIPLE_CHOICE, MULTIPLE_SELECT, and YES_NO question types.
 * For Likert scale questions, options represent the scale points (e.g., "Strongly Disagree" to "Strongly Agree").
 */
@Entity
@Table(name = AnswerOption.TABLE_NAME)
public class AnswerOption extends BaseModel {

	public static final String TABLE_NAME = "answer_option";
	public static final String QUESTION_ID = "question_id";
	public static final String TEXT = "text";
	public static final String ORDER = "order_index";
	public static final String SCORE_WEIGHT = "score_weight";
	public static final String IS_CORRECT = "is_correct";

	/**
	 * Reference to the question this option belongs to
	 */
	@Column(name = QUESTION_ID, length = 255, nullable = false)
	private String questionId;

	/**
	 * The text displayed for this option (e.g., "Strongly Agree", "Yes", "Never")
	 */
	@Column(name = TEXT, length = 512, nullable = false)
	private String text;

	/**
	 * Order of this option within the question's options (1-indexed)
	 */
	@Column(name = ORDER, nullable = false)
	private Integer order;

	/**
	 * Score weight for this option (used in automatic scoring)
	 * For Likert scales: 1-5, for yes/no: 0 or 1, etc.
	 */
	@Column(name = SCORE_WEIGHT)
	private Integer scoreWeight = 0;

	/**
	 * Whether this is a "correct" or indicative option (used for certain assessment types)
	 */
	@Column(name = IS_CORRECT, nullable = false)
	private boolean isCorrect = false;

	public String getQuestionId() {
		return questionId;
	}

	public void setQuestionId(String questionId) {
		this.questionId = questionId;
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

	public Integer getScoreWeight() {
		return scoreWeight;
	}

	public void setScoreWeight(Integer scoreWeight) {
		this.scoreWeight = scoreWeight;
	}

	public boolean isCorrect() {
		return isCorrect;
	}

	public void setCorrect(boolean correct) {
		isCorrect = correct;
	}
}
