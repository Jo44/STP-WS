package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.NotExistPhotoException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Photo does not exist
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class NotExistPhotoExceptionMapper extends AbstractExceptionMapper<NotExistPhotoException> {

	/**
	 * Constructor
	 */
	public NotExistPhotoExceptionMapper() {
		super(HTTPCode.NotFound, ErrorCode.NOT_EXIST_PHOTO);
	}
}
