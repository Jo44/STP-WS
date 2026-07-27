package fr.stp_ws.presentation.mapper;

import fr.stp_ws.domain.exception.MaxPhotoException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.HTTPCode;
import jakarta.ws.rs.ext.Provider;

/**
 * Exception mapper - Maximum photos reached
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Provider
public class MaxPhotoExceptionMapper extends AbstractExceptionMapper<MaxPhotoException> {

	/**
	 * Constructor
	 */
	public MaxPhotoExceptionMapper() {
		super(HTTPCode.Forbidden, ErrorCode.MAX_PHOTOS);
	}
}
