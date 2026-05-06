/*
 * Created On: 2025-08-23 23:13:15
 * Project: psyche
 */
package io.foundry.psyche.domain.response.model;

import io.foundry.psyche.core.infra.models.BaseModel;
import io.foundry.psyche.core.scoring.ScoredResponse;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Represents a response to a single question within an assessment result.
 * Each response is linked to a specific assessment result and question.
 */
@Entity
@Table(name = Response.TABLE_NAME)
public class Response extends BaseModel implements ScoredResponse {

	public static final String TABLE_NAME = "response";
	public static final String RESULT_ID = "result_id";
	public static final String QUESTION_ID = "question_id";
	public static final String SELECTED_OPTION_ID = "selected_option_id";
	public static final String TEXT_ANSWER = "text_answer";
	public static final String SCORE = "score";

	/**
	 * Reference to the assessment result this response belongs to
	 */
	@Column(name = RESULT_ID, length = 255, nullable = false)
	private String resultId;

	/**
	 * Reference to the question this response is for
	 */
	@Column(name = QUESTION_ID, length = 255, nullable = false)
	private String questionId;

	/**
	 * Reference to the selected answer option (for MULTIPLE_CHOICE, MULTIPLE_SELECT, YES_NO, LIKERT_SCALE)
	 * Null for TEXT type questions
	 */
	@Column(name = SELECTED_OPTION_ID, length = 255)
	private String selectedOptionId;

	/**
	 * Text answer provided by the participant (for TEXT type questions or additional comments)
	 */
	@Column(name = TEXT_ANSWER, length = 4096)
	private String textAnswer;

	/**
	 * Score awarded for this response (calculated based on the selected option's weight)
	 */
	@Column(name = SCORE)
	private Integer score = 0;

	public String getResultId() {
		return resultId;
	}

	public void setResultId(String resultId) {
		this.resultId = resultId;
	}

	public String getQuestionId() {
		return questionId;
	}

	public void setQuestionId(String questionId) {
		this.questionId = questionId;
	}

	public String getSelectedOptionId() {
		return selectedOptionId;
	}

	public void setSelectedOptionId(String selectedOptionId) {
		this.selectedOptionId = selectedOptionId;
	}

	public String getTextAnswer() {
		return textAnswer;
	}

	public void setTextAnswer(String textAnswer) {
		this.textAnswer = textAnswer;
	}

	public Integer getScore() {
		return score;
	}

	public void setScore(Integer score) {
		this.score = score;
	}
}
