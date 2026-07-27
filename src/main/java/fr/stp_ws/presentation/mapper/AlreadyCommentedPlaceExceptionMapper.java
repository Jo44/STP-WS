package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.AlreadyCommentedPlaceException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Place already commented
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class AlreadyCommentedPlaceExceptionMapper extends AbstractExceptionMapper<AlreadyCommentedPlaceException> {

	/**
	 * Constructor
	 */
	public AlreadyCommentedPlaceExceptionMapper() {
		super(HTTPCode.Conflict, ErrorCode.ALREADY_COMMENTED_PLACE);
	}
}
