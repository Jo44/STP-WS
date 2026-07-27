package fr.stp_ws.domain.model.dto.resource.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import fr.stp_ws.domain.model.miscellaneous.EntityType;

/**
 * Placelist creation DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlacelistCreateDTO {

	private Boolean visibility;
	private EntityType type;
	private String title;
	private String description;

	/**
	 * Constructor
	 */
	public PlacelistCreateDTO() {
		super();
	}

	/* Getters / Setters */

	public Boolean getVisibility() {
		return visibility;
	}

	public void setVisibility(Boolean visibility) {
		this.visibility = visibility;
	}

	public EntityType getType() {
		return type;
	}

	public void setType(EntityType type) {
		this.type = type;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}
