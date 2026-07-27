package fr.stp_ws.presentation.exception;

import fr.stp_ws.domain.exception.FunctionalException;

/**
 * Functional exception - Invalid authorization
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class InvalidAuthorizationException extends FunctionalException {

	private static final long serialVersionUID = 930448801449184469L;

	/**
	 * Constructor
	 *
	 * @param message String
	 */
	public InvalidAuthorizationException(String message) {
		super(message);
	}
}
