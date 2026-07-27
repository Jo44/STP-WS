package fr.stp_ws.presentation.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.Principal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.presentation.exception.UnauthorizedException;

/**
 * Security context components tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class SecurityContextComponentsTest {

	/**
	 * Should expose user ID as principal name
	 */
	@Test
	@DisplayName("Should expose user ID as principal name")
	void shouldExposeUserIdAsPrincipalName() {
		// Given
		UserPrincipal principal = new UserPrincipal(TestConstants.OTHER_ID);
		// When
		String principalName = principal.getName();
		// Then
		assertEquals(String.valueOf(TestConstants.OTHER_ID), principalName);
	}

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

	/**
	 * Should extract user ID from security context
	 */
	@Test
	@DisplayName("Should extract user ID from security context")
	void shouldExtractUserIdFromSecurityContext() throws Exception {
		// Given
		TokenSecurityContext securityContext = new TokenSecurityContext(new UserPrincipal(TestConstants.OTHER_ID),
				false, "Bearer");
		// When
		Integer userId = SecurityContextUser.getUserID(securityContext);
		// Then
		assertEquals(TestConstants.OTHER_ID, userId);
	}

	/**
	 * Should reject missing principal in security context
	 */
	@Test
	@DisplayName("Should reject missing principal in security context")
	void shouldRejectMissingPrincipalInSecurityContext() {
		// Given
		TokenSecurityContext securityContext = new TokenSecurityContext(null, false, "Bearer");
		// Then
		assertThrows(UnauthorizedException.class, () -> SecurityContextUser.getUserID(securityContext));
	}

	/**
	 * Should reject non-numeric principal ID
	 */
	@Test
	@DisplayName("Should reject non numeric principal ID")
	void shouldRejectNonNumericPrincipalId() {
		// Given
		Principal principal = new Principal() {
			@Override
			public String getName() {
				return "abc";
			}
		};
		// When
		TokenSecurityContext securityContext = new TokenSecurityContext(principal, false, "Bearer");
		// Then
		assertThrows(UnauthorizedException.class, () -> SecurityContextUser.getUserID(securityContext));
	}
}
