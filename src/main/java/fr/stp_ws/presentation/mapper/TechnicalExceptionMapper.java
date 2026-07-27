package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Technical exception
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class TechnicalExceptionMapper extends AbstractExceptionMapper<TechnicalException> {

	/**
	 * Constructor
	 */
	public TechnicalExceptionMapper() {
		super(HTTPCode.InternalServerError, ErrorCode.TECHNICAL_ERROR);
	}
}
