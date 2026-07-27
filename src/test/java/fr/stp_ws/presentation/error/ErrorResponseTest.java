package fr.stp_ws.presentation.error;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Error response tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class ErrorResponseTest {

	/**
	 * Should initialize default constructor
	 */
	@Test
	@DisplayName("Should initialize default constructor")
	void shouldInitializeDefaultConstructor() {
		// When
		ErrorResponse response = new ErrorResponse();
		// Then
		assertNotNull(response.getTimestamp());
		assertNotNull(response.getErrors());
		assertEquals(0, response.getErrors().size());
	}

	/**
	 * Should initialize constructor without field errors
	 */
	@Test
	@DisplayName("Should initialize constructor without field errors")
	void shouldInitializeConstructorWithoutFieldErrors() {
		// When
		ErrorResponse response = new ErrorResponse(HTTPCode.BadRequest, ErrorCode.INVALID_REQUEST);
		// Then
		assertEquals(HTTPCode.BadRequest.getCode(), response.getStatus());
		assertEquals(HTTPCode.BadRequest.getDetail(), response.getDetail());
		assertEquals(ErrorCode.INVALID_REQUEST.getName(), response.getCode());
		assertEquals(0, response.getErrors().size());
	}

	/**
	 * Should copy field errors and expose unmodifiable list
	 */
	@Test
	@DisplayName("Should copy field errors and expose unmodifiable list")
	void shouldCopyFieldErrorsAndExposeUnmodifiableList() {
		// Given
		List<FieldError> errors = new ArrayList<>();
		errors.add(new FieldError("field", ErrorCode.REQUIRED.getName(), "required"));
		// When
		ErrorResponse response = new ErrorResponse(HTTPCode.UnprocessableEntity, ErrorCode.INVALID_REQUEST, errors);
		errors.clear();
		// Then
		assertEquals(1, response.getErrors().size());
		assertThrows(UnsupportedOperationException.class, () -> response.getErrors().add(new FieldError()));
	}
}
