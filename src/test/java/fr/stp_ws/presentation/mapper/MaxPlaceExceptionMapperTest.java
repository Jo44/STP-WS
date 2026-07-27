package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.MaxPlaceException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Max place exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class MaxPlaceExceptionMapperTest {

	/**
	 * Should return precondition failed for max places
	 */
	@Test
	@DisplayName("Should return precondition failed for max places")
	void shouldReturnPreconditionFailedForMaxPlaces() {
		// Given
		MaxPlaceExceptionMapper mapper = new MaxPlaceExceptionMapper();
		MaxPlaceException exception = new MaxPlaceException("Max places reached");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.Forbidden.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.Forbidden.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.Forbidden.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.MAX_PLACES.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
