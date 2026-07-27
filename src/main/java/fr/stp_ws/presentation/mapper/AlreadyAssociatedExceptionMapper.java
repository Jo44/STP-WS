package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.AlreadyAssociatedException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Entity already associated
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class AlreadyAssociatedExceptionMapper extends AbstractExceptionMapper<AlreadyAssociatedException> {

	/**
	 * Constructor
	 */
	public AlreadyAssociatedExceptionMapper() {
		super(HTTPCode.Conflict, ErrorCode.ALREADY_ASSOCIATED);
	}
}
