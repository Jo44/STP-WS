package fr.stp_ws.presentation.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.Principal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.fixtures.TestConstants;

/**
 * Token security context test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class TokenSecurityContextTest {

	/**
	 * Should expose security context values
	 */
	@Test
	@DisplayName("Should expose security context values")
	void shouldExposeSecurityContextValues() {
		// Given
		Principal principal = new UserPrincipal(TestConstants.OTHER_ID);
		// When
		TokenSecurityContext securityContext = new TokenSecurityContext(principal, true, "Bearer");
		// Then
		assertEquals(principal, securityContext.getUserPrincipal());
		assertTrue(securityContext.isSecure());
		assertEquals("Bearer", securityContext.getAuthenticationScheme());
		assertFalse(securityContext.isUserInRole("ADMIN"));
	}
}
