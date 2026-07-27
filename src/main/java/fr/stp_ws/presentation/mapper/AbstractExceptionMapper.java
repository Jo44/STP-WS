package fr.stp_ws.presentation.mapper;

import java.util.Collections;
import java.util.List;

import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponseFactory;
import fr.stp_ws.presentation.error.FieldError;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

/**
 * Abstract exception mapper
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public abstract class AbstractExceptionMapper<T extends Exception> implements ExceptionMapper<T> {

	private final HTTPCode httpCode;
	private final ErrorCode errorCode;

	/**
	 * Constructor
	 *
	 * @param httpCode  HTTPCode
	 * @param errorCode ErrorCode
	 */
	public AbstractExceptionMapper(HTTPCode httpCode, ErrorCode errorCode) {
		super();
		this.httpCode = httpCode;
		this.errorCode = errorCode;
	}

	/**
	 * Map exception to HTTP response
	 *
	 * @param exception T
	 * @return Response
	 */
	@Override
	public Response toResponse(T exception) {
		return ErrorResponseFactory.build(getHTTPCode(exception), getErrorCode(exception), getFieldErrors(exception));
	}

	/**
	 * Get HTTP code
	 *
	 * @param exception T
	 * @return HTTPCode
	 */
	protected HTTPCode getHTTPCode(T exception) {
		return httpCode;
	}

	/**
	 * Get error code
	 *
	 * @param exception T
	 * @return ErrorCode
	 */
	protected ErrorCode getErrorCode(T exception) {
		return errorCode;
	}

	/**
	 * Get field errors
	 *
	 * @param exception T
	 * @return List<FieldError>
	 */
	protected List<FieldError> getFieldErrors(T exception) {
		return Collections.emptyList();
	}
}
