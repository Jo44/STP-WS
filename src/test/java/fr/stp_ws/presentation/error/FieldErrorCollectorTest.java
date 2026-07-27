package fr.stp_ws.presentation.error;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Field error collector tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class FieldErrorCollectorTest {

	/**
	 * Should collect error and expose invalid state
	 */
	@Test
	@DisplayName("Should collect error and expose invalid state")
	void shouldCollectErrorAndExposeInvalidState() {
		// When
		FieldErrorCollector collector = new FieldErrorCollector();
		// Then
		assertTrue(collector.isValid());
		collector.addError("field", ErrorCode.REQUIRED, "required");
		assertFalse(collector.isValid());
		assertEquals(1, collector.getErrors().size());
		assertEquals("field", collector.getErrors().get(0).getField());
	}

	/**
	 * Should reject null error code
	 */
	@Test
	@DisplayName("Should reject null error code")
	void shouldRejectNullErrorCode() {
		// When
		FieldErrorCollector collector = new FieldErrorCollector();
		// Then
		assertThrows(IllegalArgumentException.class, () -> collector.addError("field", null, "invalid"));
	}

	/**
	 * Should expose unmodifiable errors list
	 */
	@Test
	@DisplayName("Should expose unmodifiable errors list")
	void shouldExposeUnmodifiableErrorsList() {
		// When
		FieldErrorCollector collector = new FieldErrorCollector();
		collector.addError("field", ErrorCode.REQUIRED, "required");
		// Then
		assertThrows(UnsupportedOperationException.class, () -> collector.getErrors().add(new FieldError()));
	}
}
