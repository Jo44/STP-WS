package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.AlreadyExistUserException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - User already exist
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class AlreadyExistUserExceptionMapper extends AbstractExceptionMapper<AlreadyExistUserException> {

	/**
	 * Constructor
	 */
	public AlreadyExistUserExceptionMapper() {
		super(HTTPCode.Conflict, ErrorCode.ALREADY_EXIST_USER);
	}
}
