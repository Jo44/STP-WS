package fr.stp_ws.presentation.mapper;

import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import fr.stp_ws.presentation.exception.UnauthorizedException;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Unauthorized
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class UnauthorizedExceptionMapper extends AbstractExceptionMapper<UnauthorizedException> {

	/**
	 * Constructor
	 */
	public UnauthorizedExceptionMapper() {
		super(HTTPCode.Unauthorized, ErrorCode.UNAUTHORIZED);
	}
}
