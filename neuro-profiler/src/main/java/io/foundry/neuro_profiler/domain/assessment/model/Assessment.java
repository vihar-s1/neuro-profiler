/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.domain.assessment.model;

import io.foundry.neuro_profiler.core.infra.models.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Represents a neurodivergence assessment (e.g., ADHD, Autism, Anxiety, Bipolar Disorder).
 * Contains metadata about the assessment including scoring configuration.
 */
@Entity
@Table(name = Assessment.TABLE_NAME)
public class Assessment extends BaseModel {

	public static final String TABLE_NAME = "assessment";
	public static final String NAME = "name";
	public static final String DESCRIPTION = "description";
	public static final String TYPE = "type";
	public static final String TIME_LIMIT_SECONDS = "time_limit_seconds";
	public static final String PASSING_SCORE = "passing_score";
	public static final String MAX_SCORE = "max_score";
	public static final String IS_ACTIVE = "is_active";

	/**
	 * Assessment name (e.g., "ADHD Assessment", "Autism Spectrum Quotient")
	 */
	@Column(name = NAME, length = 255, nullable = false)
	private String name;

	/**
	 * Detailed description of the assessment
	 */
	@Column(name = DESCRIPTION, length = 2048)
	private String description;

	/**
	 * Assessment type/category (e.g., "ADHD", "AUTISM", "ANXIETY", "BIPOLAR", "DEPRESSION")
	 */
	@Column(name = TYPE, length = 50)
	private String type;

	/**
	 * Time limit in seconds (null means no time limit)
	 */
	@Column(name = TIME_LIMIT_SECONDS)
	private Integer timeLimitSeconds;

	/**
	 * Minimum score to indicate positive result (nullable, interpretation varies by assessment)
	 */
	@Column(name = PASSING_SCORE)
	private Integer passingScore;

	/**
	 * Maximum possible score for this assessment
	 */
	@Column(name = MAX_SCORE)
	private Integer maxScore;

	/**
	 * Whether this assessment is currently active and available for taking
	 */
	@Column(name = IS_ACTIVE, nullable = false)
	private boolean isActive = true;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Integer getTimeLimitSeconds() {
		return timeLimitSeconds;
	}

	public void setTimeLimitSeconds(Integer timeLimitSeconds) {
		this.timeLimitSeconds = timeLimitSeconds;
	}

	public Integer getPassingScore() {
		return passingScore;
	}

	public void setPassingScore(Integer passingScore) {
		this.passingScore = passingScore;
	}

	public Integer getMaxScore() {
		return maxScore;
	}

	public void setMaxScore(Integer maxScore) {
		this.maxScore = maxScore;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean active) {
		isActive = active;
	}
}
