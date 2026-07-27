package fr.stp_ws.presentation.mapper;

import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.ErrorResponseFactory;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Generic exception mapper
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Exception> {

	/**
	 * Constructor
	 */
	public GenericExceptionMapper() {
		super();
	}

	/**
	 * Map exception to HTTP response
	 *
	 * @param exception Exception
	 * @return Response
	 */
	@Override
	public Response toResponse(Exception exception) {
		return ErrorResponseFactory.build(HTTPCode.InternalServerError, ErrorCode.TECHNICAL_ERROR);
	}
}
