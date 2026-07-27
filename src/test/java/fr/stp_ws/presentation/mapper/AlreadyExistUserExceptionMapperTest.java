package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.AlreadyExistUserException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Already exist user exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class AlreadyExistUserExceptionMapperTest {

	/**
	 * Should return precondition failed for already existing user
	 */
	@Test
	@DisplayName("Should return precondition failed for already existing user")
	void shouldReturnPreconditionFailedForAlreadyExistingUser() {
		// Given
		AlreadyExistUserExceptionMapper mapper = new AlreadyExistUserExceptionMapper();
		AlreadyExistUserException exception = new AlreadyExistUserException("User already exists");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.Conflict.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.Conflict.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.Conflict.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.ALREADY_EXIST_USER.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
