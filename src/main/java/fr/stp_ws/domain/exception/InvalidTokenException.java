package fr.stp_ws.domain.exception;

/**
 * Functional exception - Invalid token
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class InvalidTokenException extends FunctionalException {

	private static final long serialVersionUID = 930448801449184469L;

	/**
	 * Constructor
	 *
	 * @param message String
	 */
	public InvalidTokenException(String message) {
		super(message);
	}
}
