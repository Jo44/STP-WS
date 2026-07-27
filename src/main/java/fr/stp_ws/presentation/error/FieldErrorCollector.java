package fr.stp_ws.presentation.error;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Field error collector
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class FieldErrorCollector {

	private final List<FieldError> errors;

	/**
	 * Constructor
	 */
	public FieldErrorCollector() {
		super();
		this.errors = new ArrayList<>();
	}

	/**
	 * Add field error
	 *
	 * @param field     String
	 * @param errorCode ErrorCode
	 * @param message   String
	 * @throws IllegalArgumentException
	 */
	public void addError(String field, ErrorCode errorCode, String message) throws IllegalArgumentException {
		if (errorCode == null) {
			throw new IllegalArgumentException("Error code cannot be null");
		}
		errors.add(new FieldError(field, errorCode.getName(), message));
	}

	/* Getters */

	public Boolean isValid() {
		return errors.isEmpty();
	}

	public List<FieldError> getErrors() {
		return Collections.unmodifiableList(errors);
	}
}
