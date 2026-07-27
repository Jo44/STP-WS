package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.MaxPlacelistException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Maximum placelists reached
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class MaxPlacelistExceptionMapper extends AbstractExceptionMapper<MaxPlacelistException> {

	/**
	 * Constructor
	 */
	public MaxPlacelistExceptionMapper() {
		super(HTTPCode.Forbidden, ErrorCode.MAX_PLACELISTS);
	}
}
