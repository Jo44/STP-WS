package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Functional exception
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class FunctionalExceptionMapper extends AbstractExceptionMapper<FunctionalException> {

	/**
	 * Constructor
	 */
	public FunctionalExceptionMapper() {
		super(HTTPCode.BadRequest, ErrorCode.FUNCTIONAL_ERROR);
	}
}
