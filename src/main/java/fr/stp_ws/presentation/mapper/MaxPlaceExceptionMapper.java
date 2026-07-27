package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.MaxPlaceException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Maximum places reached
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class MaxPlaceExceptionMapper extends AbstractExceptionMapper<MaxPlaceException> {

	/**
	 * Constructor
	 */
	public MaxPlaceExceptionMapper() {
		super(HTTPCode.Forbidden, ErrorCode.MAX_PLACES);
	}
}
