package fr.stp_ws.presentation.error;

/**
 * HTTP code enumeration
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public enum HTTPCode {

	// HTTP 400 Bad Request
	BadRequest(400, "Bad Request"),

	// HTTP 401 Unauthorized
	Unauthorized(401, "Unauthorized"),

	// HTTP 403 Forbidden
	Forbidden(403, "Forbidden"),

	// HTTP 404 Not Found
	NotFound(404, "Not Found"),

	// HTTP 409 Conflict
	Conflict(409, "Conflict"),

	// HTTP 422 Unprocessable Entity
	UnprocessableEntity(422, "Unprocessable Entity"),

	// HTTP 500 Internal Server Error
	InternalServerError(500, "Internal Server Error");

	private final int code;
	private final String detail;

	/**
	 * Constructor
	 *
	 * @param code   int
	 * @param detail String
	 */
	private HTTPCode(int code, String detail) {
		this.code = code;
		this.detail = detail;
	}

	/* Getters */

	public int getCode() {
		return code;
	}

	public String getDetail() {
		return detail;
	}
}
