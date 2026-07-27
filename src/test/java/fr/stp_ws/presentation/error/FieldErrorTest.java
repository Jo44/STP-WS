package fr.stp_ws.presentation.error;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.fixtures.TestConstants;

/**
 * Field error test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class FieldErrorTest {

	/**
	 * Should expose constructor values
	 */
	@Test
	@DisplayName("Should expose constructor values")
	void shouldExposeConstructorValues() {
		// When
		FieldError fieldError = new FieldError(TestConstants.ERROR_FIELD, TestConstants.ERROR_CODE,
				TestConstants.ERROR_MESSAGE);
		// Then
		assertEquals(TestConstants.ERROR_FIELD, fieldError.getField());
		assertEquals(TestConstants.ERROR_CODE, fieldError.getCode());
		assertEquals(TestConstants.ERROR_MESSAGE, fieldError.getMessage());
	}
}
