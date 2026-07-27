package fr.stp_ws.domain.model.miscellaneous;

import java.sql.Timestamp;

/**
 * Bug report response
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class BugReportResponse {

	private Boolean collected;
	private Timestamp date;

	/**
	 * Constructor
	 */
	public BugReportResponse() {
		super();
		this.date = new Timestamp(System.currentTimeMillis());
	}

	/**
	 * Constructor
	 *
	 * @param collected Boolean
	 */
	public BugReportResponse(Boolean collected) {
		this();
		this.collected = collected;
	}

	/* Getters */

	public Boolean isCollected() {
		return collected;
	}

	public Timestamp getDate() {
		return date;
	}
}
