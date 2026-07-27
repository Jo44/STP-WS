package fr.stp_ws.presentation.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.fixtures.TestConstants;

/**
 * User principal test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class UserPrincipalTest {

	/**
	 * Should expose user ID as principal name
	 */
	@Test
	@DisplayName("Should expose user ID as principal name")
	void shouldExposeUserIdAsPrincipalName() {
		// When
		UserPrincipal principal = new UserPrincipal(TestConstants.OTHER_ID);
		// Then
		assertEquals(String.valueOf(TestConstants.OTHER_ID), principal.getName());
	}
}
