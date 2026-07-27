package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.InvalidTokenException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Invalid token
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class InvalidTokenExceptionMapper extends AbstractExceptionMapper<InvalidTokenException> {

	/**
	 * Constructor
	 */
	public InvalidTokenExceptionMapper() {
		super(HTTPCode.Unauthorized, ErrorCode.INVALID_TOKEN);
	}
}
