package fr.stp_ws.domain.exception;

/**
 * Technical exception
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class TechnicalException extends Exception {

	private static final long serialVersionUID = 930448801449184469L;

	/**
	 * Constructor
	 *
	 * @param message String
	 */
	public TechnicalException(String message) {
		super(message);
	}
}
