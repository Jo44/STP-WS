package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Functional exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class FunctionalExceptionMapperTest {

	/**
	 * Should return precondition failed for functional exception
	 */
	@Test
	@DisplayName("Should return precondition failed for functional exception")
	void shouldReturnPreconditionFailedForFunctionalException() {
		// Given
		FunctionalExceptionMapper mapper = new FunctionalExceptionMapper();
		FunctionalException exception = new FunctionalException("Functional error");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.BadRequest.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.BadRequest.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.BadRequest.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.FUNCTIONAL_ERROR.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
