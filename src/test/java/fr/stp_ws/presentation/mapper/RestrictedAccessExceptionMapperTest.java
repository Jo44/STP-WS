package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.RestrictedAccessException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Restricted access exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class RestrictedAccessExceptionMapperTest {

	/**
	 * Should return unauthorized for restricted access
	 */
	@Test
	@DisplayName("Should return unauthorized for restricted access")
	void shouldReturnUnauthorizedForRestrictedAccess() {
		// Given
		RestrictedAccessExceptionMapper mapper = new RestrictedAccessExceptionMapper();
		RestrictedAccessException exception = new RestrictedAccessException("Restricted access");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.Forbidden.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.Forbidden.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.Forbidden.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.RESTRICTED_ACCESS.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
