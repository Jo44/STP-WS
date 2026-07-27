package fr.stp_ws.presentation.error;

import java.util.Collections;
import java.util.List;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Error response factory
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public final class ErrorResponseFactory {

	/**
	 * Constructor
	 */
	public ErrorResponseFactory() {
		super();
	}

	/**
	 * Build JSON error response
	 *
	 * @param httpCode  HTTPCode
	 * @param errorCode ErrorCode
	 * @return Response
	 */
	public static Response build(HTTPCode httpCode, ErrorCode errorCode) {
		return build(httpCode, errorCode, Collections.emptyList());
	}

	/**
	 * Build JSON error response (with field errors)
	 *
	 * @param httpCode  HTTPCode
	 * @param errorCode ErrorCode
	 * @param errors    List<FieldError>
	 * @return Response
	 */
	public static Response build(HTTPCode httpCode, ErrorCode errorCode, List<FieldError> errors) {
		return Response.status(httpCode.getCode()).entity(new ErrorResponse(httpCode, errorCode, errors))
				.type(MediaType.APPLICATION_JSON).build();
	}
}
