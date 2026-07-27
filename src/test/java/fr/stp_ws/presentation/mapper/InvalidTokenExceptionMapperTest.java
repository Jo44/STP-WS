package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.InvalidTokenException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Invalid token exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class InvalidTokenExceptionMapperTest {

	/**
	 * Should return unauthorized for invalid token
	 */
	@Test
	@DisplayName("Should return unauthorized for invalid token")
	void shouldReturnUnauthorizedForInvalidToken() {
		// Given
		InvalidTokenExceptionMapper mapper = new InvalidTokenExceptionMapper();
		InvalidTokenException exception = new InvalidTokenException("Invalid token");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.Unauthorized.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.Unauthorized.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.Unauthorized.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.INVALID_TOKEN.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
