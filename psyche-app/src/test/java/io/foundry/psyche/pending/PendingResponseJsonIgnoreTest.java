package io.foundry.psyche.pending;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.foundry.psyche.domain.response.model.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * RED scaffold for task #8 (defense-in-depth: @JsonIgnore on Response.score).
 *
 * The score-injection vulnerability (P0-3) is already neutralized by
 * hydrateScores at the engine layer. This test enforces a second line of
 * defense: the field should not deserialize from client JSON at all, so a
 * future refactor of hydrateScores can never re-expose the hole.
 *
 * Today: Jackson reads "score": 999 into Response.score = 999.
 * After @JsonIgnore on getScore/setScore (or @JsonProperty(access=READ_ONLY)):
 *   the field stays at its default (0) regardless of the input payload.
 */
class PendingResponseJsonIgnoreTest {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Test
	void responseDeserializationShouldIgnoreClientScore() throws Exception {
		String injected = """
			{
			  "questionId": "q-1",
			  "selectedOptionId": "opt-1",
			  "score": 999
			}
			""";

		Response r = MAPPER.readValue(injected, Response.class);

		assertEquals(0, r.getScore(),
			"Response.score must not deserialize from request bodies — " +
			"hydrateScores is the only authority on score values");
	}
}
