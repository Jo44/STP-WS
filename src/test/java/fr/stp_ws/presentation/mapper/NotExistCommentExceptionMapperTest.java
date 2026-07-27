package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.NotExistCommentException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponse;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Not exist comment exception mapper test
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class NotExistCommentExceptionMapperTest {

	/**
	 * Should return precondition failed for missing comment
	 */
	@Test
	@DisplayName("Should return precondition failed for missing comment")
	void shouldReturnPreconditionFailedForMissingComment() {
		// Given
		NotExistCommentExceptionMapper mapper = new NotExistCommentExceptionMapper();
		NotExistCommentException exception = new NotExistCommentException("Comment not found");
		// When
		Response response = mapper.toResponse(exception);
		// Then
		assertNotNull(response);
		assertEquals(HTTPCode.NotFound.getCode(), response.getStatus());
		assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
		ErrorResponse errorResponse = (ErrorResponse) response.getEntity();
		assertEquals(HTTPCode.NotFound.getCode(), errorResponse.getStatus());
		assertEquals(HTTPCode.NotFound.getDetail(), errorResponse.getDetail());
		assertEquals(ErrorCode.NOT_EXIST_COMMENT.getName(), errorResponse.getCode());
		assertNotNull(errorResponse.getTimestamp());
	}
}
