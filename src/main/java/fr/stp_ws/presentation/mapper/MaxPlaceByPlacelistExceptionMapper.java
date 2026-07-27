package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.MaxPlaceByPlacelistException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Maximum places by placelist reached
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class MaxPlaceByPlacelistExceptionMapper extends AbstractExceptionMapper<MaxPlaceByPlacelistException> {

	/**
	 * Constructor
	 */
	public MaxPlaceByPlacelistExceptionMapper() {
		super(HTTPCode.Forbidden, ErrorCode.MAX_PLACES_BY_PLACELIST);
	}
}
