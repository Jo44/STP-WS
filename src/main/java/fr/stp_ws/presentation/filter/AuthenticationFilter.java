package fr.stp_ws.presentation.filter;

import java.io.IOException;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.security.ITokenService;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponseFactory;
import fr.stp_ws.presentation.error.HTTPCode;
import fr.stp_ws.presentation.exception.InvalidAuthorizationException;
import fr.stp_ws.presentation.exception.UnrecognizedUserException;
import fr.stp_ws.presentation.security.TokenSecurityContext;
import fr.stp_ws.presentation.security.UserPrincipal;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;

/**
 * Authentication filter
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthenticationFilter implements ContainerRequestFilter {

	private static final Logger LOGGER = LogManager.getLogger(AuthenticationFilter.class);
	private static final Set<String> AUTH_PATHS = Set.of("api/auth/state", "api/auth/signup", "api/auth/login",
			"api/auth/refresh-stpt", "api/auth/refresh-jwt", "api/auth/logout", "auth/state", "auth/signup",
			"auth/login", "auth/refresh-stpt", "auth/refresh-jwt", "auth/logout");
	private final ITokenService tokenService;

	/**
	 * Constructor
	 *
	 * @param tokenService ITokenService
	 */
	@Inject
	public AuthenticationFilter(ITokenService tokenService) {
		this.tokenService = tokenService;
	}

	/**
	 * Filter
	 *
	 * @param requestContext ContainerRequestContext
	 * @throws IOException
	 */
	@Override
	public void filter(ContainerRequestContext requestContext) throws IOException {
		// Ignore requests related to authentication
		String path = requestContext.getUriInfo().getPath();
		if (isAuthenticationPath(path)) {
			LOGGER.debug("-> Authentication request => Access granted");
			return;
		}
		try {
			// Check request authorization
			String authHeader = requestContext.getHeaderString("Authorization");
			if (authHeader == null || !authHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
				throw new InvalidAuthorizationException("No authorization");
			}
			// Retrieve JWT
			String token = authHeader.substring(7).trim();
			if (token == null || token.isEmpty()) {
				throw new InvalidAuthorizationException("Invalid token");
			}
			// Retrieve user ID
			Integer userId = tokenService.getIDFromJWT(token);
			if (userId == null || userId <= 0) {
				throw new UnrecognizedUserException("Unrecognized user");
			}
			// Build security principal
			UserPrincipal principal = new UserPrincipal(userId);
			SecurityContext baseContext = requestContext.getSecurityContext();
			boolean isSecure = baseContext != null ? baseContext.isSecure() : false;
			String scheme = baseContext != null ? baseContext.getAuthenticationScheme() : "Bearer";
			// Set security context with authenticated principal
			TokenSecurityContext securityContext = new TokenSecurityContext(principal, isSecure, scheme);
			requestContext.setSecurityContext(securityContext);
			LOGGER.debug("-> Valid authentication => Access granted");
		} catch (FunctionalException ex) {
			LOGGER.warn("-> {} => Access denied", ex.getMessage());
			requestContext.abortWith(ErrorResponseFactory.build(HTTPCode.Unauthorized, ErrorCode.UNAUTHORIZED));
		} catch (Exception ex) {
			LOGGER.error("-> Technical error => Access denied", ex);
			requestContext
					.abortWith(ErrorResponseFactory.build(HTTPCode.InternalServerError, ErrorCode.TECHNICAL_ERROR));
		}
	}

	/**
	 * Check if request path targets an authentication endpoint
	 *
	 * @param path String
	 * @return boolean
	 */
	private boolean isAuthenticationPath(String path) {
		String normalizedPath = path != null ? path.trim().toLowerCase() : "";
		if (normalizedPath.startsWith("/")) {
			normalizedPath = normalizedPath.substring(1);
		}
		if (normalizedPath.endsWith("/")) {
			normalizedPath = normalizedPath.substring(0, normalizedPath.length() - 1);
		}
		return AUTH_PATHS.contains(normalizedPath);
	}
}
