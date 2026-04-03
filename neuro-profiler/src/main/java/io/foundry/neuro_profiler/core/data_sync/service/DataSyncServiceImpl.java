package io.foundry.neuro_profiler.core.data_sync.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.foundry.neuro_profiler.core.data_sync.client.service.DataSyncService;
import io.foundry.neuro_profiler.domain.answer_option.client.service.AnswerOptionService;
import io.foundry.neuro_profiler.domain.answer_option.model.AnswerOption;
import io.foundry.neuro_profiler.domain.assessment.client.service.AssessmentService;
import io.foundry.neuro_profiler.domain.assessment.model.Assessment;
import io.foundry.neuro_profiler.domain.question.client.service.QuestionService;
import io.foundry.neuro_profiler.domain.question.model.Question;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Singleton
public class DataSyncServiceImpl implements DataSyncService {

	private final AssessmentService assessmentService;
	private final QuestionService questionService;
	private final AnswerOptionService answerOptionService;
	private final ObjectMapper objectMapper;
	private final String configBasePath;

	@Inject
	public DataSyncServiceImpl(
			AssessmentService assessmentService,
			QuestionService questionService,
			AnswerOptionService answerOptionService,
			ObjectMapper objectMapper) {
		this.assessmentService = assessmentService;
		this.questionService = questionService;
		this.answerOptionService = answerOptionService;
		this.objectMapper = objectMapper;
		this.configBasePath = System.getenv("CONFIG_PATH") != null ?
			System.getenv("CONFIG_PATH") : "../config";
	}

	@Override
	public List<SyncResult> syncAll() {
		List<SyncResult> results = new ArrayList<>();

		// Sync assessments first
		results.addAll(syncDirectory("assessments", this::syncAssessmentFile));

		// Sync questions
		results.addAll(syncDirectory("questions", this::syncQuestionFile));

		// Sync answer options
		results.addAll(syncDirectory("answer-options", this::syncAnswerOptionFile));

		return results;
	}

	@Override
	public SyncResult syncFile(String filePath) {
		Path fullPath = Paths.get(configBasePath, filePath);
		if (!Files.exists(fullPath)) {
			return new SyncResult(filePath, "ERROR", "File not found: " + filePath, 0);
		}

		try {
			if (filePath.contains("assessments")) {
				return syncAssessmentFile(fullPath);
			} else if (filePath.contains("questions")) {
				return syncQuestionFile(fullPath);
			} else if (filePath.contains("answer-options")) {
				return syncAnswerOptionFile(fullPath);
			} else {
				return new SyncResult(filePath, "ERROR", "Unknown file type", 0);
			}
		} catch (Exception e) {
			return new SyncResult(filePath, "ERROR", e.getMessage(), 0);
		}
	}

	@Override
	public List<String> listDataFiles() {
		List<String> files = new ArrayList<>();
		files.addAll(listFilesInDirectory("assessments"));
		files.addAll(listFilesInDirectory("questions"));
		files.addAll(listFilesInDirectory("answer-options"));
		return files;
	}

	private List<SyncResult> syncDirectory(String directory, FileSyncer syncer) {
		List<SyncResult> results = new ArrayList<>();
		Path dirPath = Paths.get(configBasePath, directory);

		if (!Files.exists(dirPath)) {
			return results;
		}

		try (Stream<Path> paths = Files.walk(dirPath)) {
			paths.filter(Files::isRegularFile)
				.filter(p -> p.toString().endsWith(".json"))
				.forEach(path -> {
					try {
						results.add(syncer.sync(path));
					} catch (Exception e) {
						results.add(new SyncResult(
							path.toString(),
							"ERROR",
							e.getMessage(),
							0
						));
					}
				});
		} catch (IOException e) {
			results.add(new SyncResult(directory, "ERROR", e.getMessage(), 0));
		}

		return results;
	}

	private List<String> listFilesInDirectory(String directory) {
		Path dirPath = Paths.get(configBasePath, directory);
		if (!Files.exists(dirPath)) {
			return List.of();
		}

		try (Stream<Path> paths = Files.walk(dirPath)) {
			return paths.filter(Files::isRegularFile)
				.filter(p -> p.toString().endsWith(".json"))
				.map(p -> directory + "/" + p.getFileName())
				.collect(Collectors.toList());
		} catch (IOException e) {
			return List.of();
		}
	}

	private SyncResult syncAssessmentFile(Path path) throws IOException {
		AssessmentConfig config = objectMapper.readValue(path.toFile(), AssessmentConfig.class);

		Assessment assessment = new Assessment();
		assessment.setName(config.name);
		assessment.setDescription(config.description);
		assessment.setType(config.type);
		assessment.setTimeLimitSeconds(config.timeLimitSeconds);
		assessment.setPassingScore(config.passingScore);
		assessment.setMaxScore(config.maxScore);
		assessment.setActive(config.isActive);

		Assessment created = assessmentService.create(assessment);
		return new SyncResult(
			path.toString(),
			created != null ? "SUCCESS" : "ERROR",
			created != null ? "Created assessment: " + config.name : "Failed to create assessment",
			created != null ? 1 : 0
		);
	}

	private SyncResult syncQuestionFile(Path path) throws IOException {
		List<QuestionConfig> configs = objectMapper.readValue(
			path.toFile(),
			objectMapper.getTypeFactory().constructCollectionType(List.class, QuestionConfig.class)
		);

		int created = 0;
		for (QuestionConfig config : configs) {
			Question question = new Question();
			question.setAssessmentId(config.assessmentId);
			question.setText(config.text);
			question.setOrder(config.order);
			question.setType(config.type);
			question.setPoints(config.points);
			question.setRequired(config.required);

			if (questionService.create(question) != null) {
				created++;
			}
		}

		return new SyncResult(path.toString(), "SUCCESS", "Created " + created + " questions", created);
	}

	private SyncResult syncAnswerOptionFile(Path path) throws IOException {
		List<AnswerOptionConfig> configs = objectMapper.readValue(
			path.toFile(),
			objectMapper.getTypeFactory().constructCollectionType(List.class, AnswerOptionConfig.class)
		);

		int created = 0;
		for (AnswerOptionConfig config : configs) {
			AnswerOption option = new AnswerOption();
			option.setQuestionId(config.questionId);
			option.setText(config.text);
			option.setOrder(config.order);
			option.setScoreWeight(config.scoreWeight);
			option.setCorrect(config.isCorrect);

			if (answerOptionService.create(option) != null) {
				created++;
			}
		}

		return new SyncResult(path.toString(), "SUCCESS", "Created " + created + " answer options", created);
	}

	@FunctionalInterface
	private interface FileSyncer {
		SyncResult sync(Path path) throws Exception;
	}

	// Config DTOs
	private static class AssessmentConfig {
		public String name;
		public String description;
		public String type;
		public Integer timeLimitSeconds;
		public Integer passingScore;
		public Integer maxScore;
		public boolean isActive;
		public String scoringEngineType;
	}

	private static class QuestionConfig {
		public String assessmentId;
		public String text;
		public Integer order;
		public String type;
		public Integer points;
		public boolean required;
	}

	private static class AnswerOptionConfig {
		public String questionId;
		public String text;
		public Integer order;
		public Integer scoreWeight;
		public boolean isCorrect;
	}
}
