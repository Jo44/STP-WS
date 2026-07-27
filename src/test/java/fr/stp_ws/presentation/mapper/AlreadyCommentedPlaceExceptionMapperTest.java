package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.AlreadyCommentedPlaceException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Already commented place exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class AlreadyCommentedPlaceExceptionMapperTest {

	/**
	 * Should return precondition failed for already commented place
	 */
	@Test
	@DisplayName("Should return precondition failed for already commented place")
	void shouldReturnPreconditionFailedForAlreadyCommentedPlace() {
		// Given
		AlreadyCommentedPlaceExceptionMapper mapper = new AlreadyCommentedPlaceExceptionMapper();
		AlreadyCommentedPlaceException exception = new AlreadyCommentedPlaceException("Place already commented");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.Conflict.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.Conflict.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.Conflict.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.ALREADY_COMMENTED_PLACE.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
