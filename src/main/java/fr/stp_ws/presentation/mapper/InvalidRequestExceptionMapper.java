package fr.stp_ws.presentation.mapper;

import java.util.List;

import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldError;
import fr.stp_ws.presentation.error.HTTPCode;
import fr.stp_ws.presentation.exception.InvalidRequestException;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Invalid request
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class InvalidRequestExceptionMapper extends AbstractExceptionMapper<InvalidRequestException> {

	/**
	 * Constructor
	 */
	public InvalidRequestExceptionMapper() {
		super(HTTPCode.BadRequest, ErrorCode.INVALID_REQUEST);
	}

	/**
	 * Get HTTP code
	 *
	 * @param exception InvalidRequestException
	 * @return HTTPCode
	 */
	@Override
	protected HTTPCode getHTTPCode(InvalidRequestException exception) {
		HTTPCode httpCode = HTTPCode.BadRequest;
		if (exception.hasErrors()) {
			httpCode = HTTPCode.UnprocessableEntity;
		}
		return httpCode;
	}

	/**
	 * Get error code
	 *
	 * @param exception InvalidRequestException
	 * @return ErrorCode
	 */
	@Override
	protected ErrorCode getErrorCode(InvalidRequestException exception) {
		return exception.getErrorCode();
	}

	/**
	 * Get field errors
	 *
	 * @param exception InvalidRequestException
	 * @return List<FieldError>
	 */
	@Override
	protected List<FieldError> getFieldErrors(InvalidRequestException exception) {
		return exception.getErrors();
	}
}
