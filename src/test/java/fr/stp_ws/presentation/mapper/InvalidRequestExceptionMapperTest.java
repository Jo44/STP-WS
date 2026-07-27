package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.ErrorResponseFactory;
import fr.stp_ws.presentation.error.FieldError;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.error.HTTPCode;
import fr.stp_ws.presentation.exception.InvalidRequestException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Invalid request exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class InvalidRequestExceptionMapperTest {

	/**
	 * Should return precondition failed for invalid request
	 */
	@Test
	@DisplayName("Should return precondition failed for invalid request")
	void shouldReturnPreconditionFailedForInvalidRequest() {
		// Given
		InvalidRequestExceptionMapper mapper = new InvalidRequestExceptionMapper();
		InvalidRequestException exception = new InvalidRequestException("Invalid request", ErrorCode.INVALID_REQUEST,
				null);
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.BadRequest.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertNotNull(errorResponse);
		assertEquals(HTTPCode.BadRequest.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.BadRequest.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.INVALID_REQUEST.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}

	/**
	 * Should build error response with validation errors
	 */
	@Test
	@DisplayName("Should build error response with validation errors")
	void shouldBuildErrorResponseWithValidationErrors() {
		// Given
		List<FieldError> errors = List.of(new FieldError("field", ErrorCode.REQUIRED.getName(), "empty"));
		// When
		Response response = ErrorResponseFactory.build(HTTPCode.BadRequest, ErrorCode.INVALID_REQUEST, errors);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.BadRequest.getCode(), response.getStatus());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(1, errorResponse.getErrors().size());
		assertEquals("field", errorResponse.getErrors().get(0).getField());
	}

	/**
	 * Should expose immutable field errors from collector
	 */
	@Test
	@DisplayName("Should expose immutable field errors from collector")
	void shouldExposeImmutableFieldErrorsFromCollector() {
		// When
		FieldErrorCollector collector = new FieldErrorCollector();
		collector.addError("id", ErrorCode.INVALID_VALUE, "invalid");
		// Then
		assertFalse(collector.isValid());
		List<FieldError> errors = collector.getErrors();
		assertEquals(1, errors.size());
		assertThrows(UnsupportedOperationException.class, () -> errors.add(new FieldError()));
	}

	/**
	 * Should reject null error code when collecting field error
	 */
	@Test
	@DisplayName("Should reject null error code when collecting field error")
	void shouldRejectNullErrorCodeWhenCollectingFieldError() {
		// When
		FieldErrorCollector collector = new FieldErrorCollector();
		// Then
		assertTrue(collector.isValid());
		assertThrows(IllegalArgumentException.class, () -> collector.addError("field", null, "invalid"));
	}

	/**
	 * Should expose HTTPCode code and details
	 */
	@Test
	@DisplayName("Should expose HTTPCode code and details")
	void shouldExposeHttpCodeCodeAndDetails() {
		// When & Then
		assertEquals(400, HTTPCode.BadRequest.getCode());
		assertEquals("Bad Request", HTTPCode.BadRequest.getDetail());
		assertEquals(422, HTTPCode.UnprocessableEntity.getCode());
	}

	/**
	 * Should expose ErrorCode name
	 */
	@Test
	@DisplayName("Should expose ErrorCode name")
	void shouldExposeErrorCodeName() {
		// When & Then
		assertEquals("INVALID_REQUEST", ErrorCode.INVALID_REQUEST.getName());
	}

	/**
	 * Should expose FieldError values
	 */
	@Test
	@DisplayName("Should expose FieldError values")
	void shouldExposeFieldErrorValues() {
		// When
		FieldError error = new FieldError("field", "CODE", "message");
		// Then
		assertEquals("field", error.getField());
		assertEquals("CODE", error.getCode());
		assertEquals("message", error.getMessage());
	}
}
