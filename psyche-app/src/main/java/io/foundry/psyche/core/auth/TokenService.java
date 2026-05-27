package io.foundry.psyche.core.auth;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.InternalServerErrorException;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

@ApplicationScoped
public class TokenService {

	private static final Logger LOG = Logger.getLogger(TokenService.class);

	@ConfigProperty(name = "quarkus.oidc.auth-server-url")
	String authServerUrl;

	@ConfigProperty(name = "quarkus.oidc.client-id")
	String clientId;

	@ConfigProperty(name = "quarkus.oidc.credentials.secret")
	String clientSecret;

	private final HttpClient http = HttpClient.newBuilder()
		.connectTimeout(Duration.ofSeconds(5))
		.build();

	public TokenResponse login(String username, String password) {
		return callTokenEndpoint(Map.of(
			"grant_type", "password",
			"username", username,
			"password", password,
			"client_id", clientId,
			"client_secret", clientSecret,
			"scope", "openid profile email"
		));
	}

	public TokenResponse refresh(String refreshToken) {
		return callTokenEndpoint(Map.of(
			"grant_type", "refresh_token",
			"refresh_token", refreshToken,
			"client_id", clientId,
			"client_secret", clientSecret
		));
	}

	public void logout(String refreshToken) {
		String body = formEncode(Map.of(
			"client_id", clientId,
			"client_secret", clientSecret,
			"refresh_token", refreshToken
		));

		try {
			HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(authServerUrl + "/protocol/openid-connect/logout"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(body))
				.timeout(Duration.ofSeconds(5))
				.build();

			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() >= 400) {
				LOG.warnf("Logout returned status %d", response.statusCode());
			}
		} catch (IOException | InterruptedException e) {
			LOG.errorf(e, "Logout call to identity provider failed");
		}
	}

	private TokenResponse callTokenEndpoint(Map<String, String> params) {
		String body = formEncode(params);
		try {
			HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(authServerUrl + "/protocol/openid-connect/token"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(body))
				.timeout(Duration.ofSeconds(5))
				.build();

			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

			if (response.statusCode() == 401 || response.statusCode() == 400) {
				throw new BadRequestException("Invalid credentials");
			}
			if (response.statusCode() != 200) {
				LOG.errorf("Identity provider returned %d: %s", response.statusCode(), response.body());
				throw new InternalServerErrorException("Authentication service unavailable");
			}

			return TokenResponse.parse(response.body());

		} catch (BadRequestException | InternalServerErrorException e) {
			throw e;
		} catch (IOException | InterruptedException e) {
			LOG.errorf(e, "Failed to reach identity provider");
			throw new InternalServerErrorException("Authentication service unavailable");
		}
	}

	private String formEncode(Map<String, String> params) {
		return params.entrySet().stream()
			.map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)
				+ "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
			.collect(Collectors.joining("&"));
	}
}
