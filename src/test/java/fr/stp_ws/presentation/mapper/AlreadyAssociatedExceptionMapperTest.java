package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.AlreadyAssociatedException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Already associated exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class AlreadyAssociatedExceptionMapperTest {

	/**
	 * Should return precondition failed for already associated entities
	 */
	@Test
	@DisplayName("Should return precondition failed for already associated entities")
	void shouldReturnPreconditionFailedForAlreadyAssociatedEntities() {
		// Given
		AlreadyAssociatedExceptionMapper mapper = new AlreadyAssociatedExceptionMapper();
		AlreadyAssociatedException exception = new AlreadyAssociatedException("Entities already associated");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.Conflict.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.Conflict.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.Conflict.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.ALREADY_ASSOCIATED.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
