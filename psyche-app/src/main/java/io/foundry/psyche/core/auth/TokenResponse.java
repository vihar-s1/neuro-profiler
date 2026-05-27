package io.foundry.psyche.core.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TokenResponse {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	@JsonProperty("access_token")
	public String accessToken;

	@JsonProperty("expires_in")
	public int expiresIn;

	@JsonProperty("refresh_token")
	public String refreshToken;

	@JsonProperty("refresh_expires_in")
	public int refreshExpiresIn;

	@JsonProperty("token_type")
	public String tokenType;

	public static TokenResponse parse(String json) {
		try {
			return MAPPER.readValue(json, TokenResponse.class);
		} catch (Exception e) {
			throw new RuntimeException("Failed to parse token response", e);
		}
	}
}
