package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.NotExistPlacelistException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Not exist placelist exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class NotExistPlacelistExceptionMapperTest {

	/**
	 * Should return precondition failed for missing placelist
	 */
	@Test
	@DisplayName("Should return precondition failed for missing placelist")
	void shouldReturnPreconditionFailedForMissingPlacelist() {
		// Given
		NotExistPlacelistExceptionMapper mapper = new NotExistPlacelistExceptionMapper();
		NotExistPlacelistException exception = new NotExistPlacelistException("Placelist not found");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.NotFound.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.NotFound.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.NotFound.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.NOT_EXIST_PLACELIST.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
