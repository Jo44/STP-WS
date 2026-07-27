package fr.stp_ws.presentation.exception;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldError;

/**
 * Functional exception - Invalid request
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class InvalidRequestException extends FunctionalException {

	private static final long serialVersionUID = 930448801449184469L;
	private final ErrorCode errorCode;
	private final List<FieldError> errors;

	/**
	 * Constructor
	 *
	 * @param message   String
	 * @param errorCode ErrorCode
	 * @param errors    List<FieldError>
	 */
	public InvalidRequestException(String message, ErrorCode errorCode, List<FieldError> errors) {
		super(message);
		if (errorCode == null) {
			throw new IllegalArgumentException("Error code cannot be null");
		}
		this.errorCode = errorCode;
		this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
	}

	/* Getters */

	public ErrorCode getErrorCode() {
		return errorCode;
	}

	public List<FieldError> getErrors() {
		return Collections.unmodifiableList(errors);
	}

	public Boolean hasErrors() {
		return !errors.isEmpty();
	}
}
