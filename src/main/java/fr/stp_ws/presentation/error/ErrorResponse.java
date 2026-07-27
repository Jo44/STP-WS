package fr.stp_ws.presentation.error;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Error response model
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class ErrorResponse {

	private int status;
	private String detail;
	private String code;
	private Timestamp timestamp;
	private List<FieldError> errors;

	/**
	 * Constructor
	 */
	public ErrorResponse() {
		super();
		this.timestamp = new Timestamp(System.currentTimeMillis());
		this.errors = new ArrayList<>();
	}

	/**
	 * Constructor
	 *
	 * @param httpCode  HTTPCode
	 * @param errorCode ErrorCode
	 */
	public ErrorResponse(HTTPCode httpCode, ErrorCode errorCode) {
		this(httpCode, errorCode, Collections.emptyList());
	}

	/**
	 * Constructor
	 *
	 * @param httpCode  HTTPCode
	 * @param errorCode ErrorCode
	 * @param errors    List<FieldError>
	 */
	public ErrorResponse(HTTPCode httpCode, ErrorCode errorCode, List<FieldError> errors) {
		this();
		this.status = httpCode.getCode();
		this.detail = httpCode.getDetail();
		this.code = errorCode.getName();
		this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
	}

	/* Getters */

	public int getStatus() {
		return status;
	}

	public String getDetail() {
		return detail;
	}

	public String getCode() {
		return code;
	}

	public Timestamp getTimestamp() {
		return timestamp;
	}

	public List<FieldError> getErrors() {
		return Collections.unmodifiableList(errors);
	}
}
