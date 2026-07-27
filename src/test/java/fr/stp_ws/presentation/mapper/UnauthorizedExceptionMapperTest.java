package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import fr.stp_ws.presentation.exception.UnauthorizedException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Unauthorized exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class UnauthorizedExceptionMapperTest {

	/**
	 * Should return unauthorized error response
	 */
	@Test
	@DisplayName("Should return unauthorized error response")
	void shouldReturnUnauthorizedErrorResponse() {
		// Given
		UnauthorizedExceptionMapper mapper = new UnauthorizedExceptionMapper();
		UnauthorizedException exception = new UnauthorizedException("Unauthorized");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.Unauthorized.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.Unauthorized.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.Unauthorized.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.UNAUTHORIZED.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
