package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.NotExistPlacelistException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Placelist does not exist
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class NotExistPlacelistExceptionMapper extends AbstractExceptionMapper<NotExistPlacelistException> {

	/**
	 * Constructor
	 */
	public NotExistPlacelistExceptionMapper() {
		super(HTTPCode.NotFound, ErrorCode.NOT_EXIST_PLACELIST);
	}
}
