package fr.stp_ws.presentation.security;

import fr.stp_ws.presentation.exception.UnauthorizedException;
import jakarta.ws.rs.core.SecurityContext;

/**
 * Security context user
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public final class SecurityContextUser {

	/**
	 * Constructor
	 */
	public SecurityContextUser() {
		super();
	}

	/**
	 * Get user ID from security context
	 *
	 * @param securityContext SecurityContext
	 * @return Integer
	 * @throws UnauthorizedException
	 */
	public static Integer getUserID(SecurityContext securityContext) throws UnauthorizedException {
		Integer userId = null;
		if (securityContext == null || securityContext.getUserPrincipal() == null) {
			throw new UnauthorizedException("Unauthorized");
		}
		try {
			userId = Integer.parseInt(securityContext.getUserPrincipal().getName());
		} catch (NumberFormatException ex) {
			throw new UnauthorizedException("Unauthorized");
		}
		return userId;
	}
}
