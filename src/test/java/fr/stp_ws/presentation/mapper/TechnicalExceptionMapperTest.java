package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Technical exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class TechnicalExceptionMapperTest {

	/**
	 * Should return service unavailable for technical exception
	 */
	@Test
	@DisplayName("Should return service unavailable for technical exception")
	void shouldReturnServiceUnavailableForTechnicalException() {
		// Given
		TechnicalExceptionMapper mapper = new TechnicalExceptionMapper();
		TechnicalException exception = new TechnicalException("Technical error");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.InternalServerError.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.InternalServerError.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.InternalServerError.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.TECHNICAL_ERROR.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
