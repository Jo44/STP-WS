package fr.stp_ws.domain.model.dto.resource.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Photo creation DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PhotoCreateDTO {

	private String url;
	private String description;

	/**
	 * Constructor
	 */
	public PhotoCreateDTO() {
		super();
	}

	/* Getters / Setters */

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}
