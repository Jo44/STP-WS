package fr.stp_ws.presentation.error;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Error response factory tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class ErrorResponseFactoryTest {

	/**
	 * Should build response without field errors
	 */
	@Test
	@DisplayName("Should build response without field errors")
	void shouldBuildResponseWithoutFieldErrors() {
		// When
		Response response = ErrorResponseFactory.build(HTTPCode.BadRequest, ErrorCode.INVALID_REQUEST);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.BadRequest.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse entity = (ErrorResponse) response.getEntity();
		assertNotNull(entity);
		assertEquals(ErrorCode.INVALID_REQUEST.getName(), entity.getCode());
		assertEquals(0, entity.getErrors().size());
	}

	/**
	 * Should build response with field errors
	 */
	@Test
	@DisplayName("Should build response with field errors")
	void shouldBuildResponseWithFieldErrors() {
		// Given
		List<FieldError> errors = List.of(new FieldError("field", ErrorCode.REQUIRED.getName(), "required"));
		// When
		Response response = ErrorResponseFactory.build(HTTPCode.UnprocessableEntity, ErrorCode.INVALID_REQUEST, errors);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.UnprocessableEntity.getCode(), response.getStatus());
		ErrorResponse entity = (ErrorResponse) response.getEntity();
		assertEquals(1, entity.getErrors().size());
		assertEquals("field", entity.getErrors().get(0).getField());
	}
}
