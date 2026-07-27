package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.RestrictedAccessException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Restricted access
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class RestrictedAccessExceptionMapper extends AbstractExceptionMapper<RestrictedAccessException> {

	/**
	 * Constructor
	 */
	public RestrictedAccessExceptionMapper() {
		super(HTTPCode.Forbidden, ErrorCode.RESTRICTED_ACCESS);
	}
}
