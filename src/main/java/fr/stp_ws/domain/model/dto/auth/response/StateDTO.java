package fr.stp_ws.domain.model.dto.auth.response;

/**
 * State DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class StateDTO {

	private Boolean online;

	/**
	 * Constructor
	 */
	public StateDTO() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param online Boolean
	 */
	public StateDTO(Boolean online) {
		this();
		this.online = online;
	}

	/* Getter / Setter */

	public Boolean getOnline() {
		return online;
	}

	public void setOnline(Boolean online) {
		this.online = online;
	}
}
