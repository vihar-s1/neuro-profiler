package io.foundry.psyche.core.auth;

import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/auth")
public class AuthRestAPI {

	@Inject TokenService tokenService;

	@POST
	@Path("/login")
	@PermitAll
	public TokenResponse login(LoginRequest request) {
		if (request == null || request.username() == null || request.password() == null) {
			throw new BadRequestException("username and password are required");
		}
		return tokenService.login(request.username(), request.password());
	}

	@POST
	@Path("/refresh")
	@PermitAll
	public TokenResponse refresh(RefreshRequest request) {
		if (request == null || request.refreshToken() == null) {
			throw new BadRequestException("refreshToken is required");
		}
		return tokenService.refresh(request.refreshToken());
	}

	@POST
	@Path("/logout")
	@RolesAllowed({"psyche-admin", "psyche-clinician", "psyche-participant"})
	public void logout(RefreshRequest request, @Context SecurityContext securityContext) {
		if (request == null || request.refreshToken() == null) {
			throw new BadRequestException("refreshToken is required");
		}
		tokenService.logout(request.refreshToken());
	}

	public record LoginRequest(String username, String password) {}
	public record RefreshRequest(String refreshToken) {}
}
