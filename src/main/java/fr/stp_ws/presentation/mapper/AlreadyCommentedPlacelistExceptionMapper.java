package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.AlreadyCommentedPlacelistException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Placelist already commented
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class AlreadyCommentedPlacelistExceptionMapper
		extends AbstractExceptionMapper<AlreadyCommentedPlacelistException> {

	/**
	 * Constructor
	 */
	public AlreadyCommentedPlacelistExceptionMapper() {
		super(HTTPCode.Conflict, ErrorCode.ALREADY_COMMENTED_PLACELIST);
	}
}
