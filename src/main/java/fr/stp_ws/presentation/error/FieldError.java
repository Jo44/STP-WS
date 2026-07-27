package fr.stp_ws.presentation.error;

/**
 * Field error model
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class FieldError {

	private String field;
	private String code;
	private String message;

	/**
	 * Constructor
	 */
	public FieldError() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param field   String
	 * @param code    String
	 * @param message String
	 */
	public FieldError(String field, String code, String message) {
		this.field = field;
		this.code = code;
		this.message = message;
	}

	/* Getters */

	public String getField() {
		return field;
	}

	public String getCode() {
		return code;
	}

	public String getMessage() {
		return message;
	}
}
