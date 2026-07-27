package fr.stp_ws.domain.model.dto.resource.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Placelist update DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlacelistUpdateDTO extends PlacelistCreateDTO {

	private Integer id;

	/**
	 * Constructor
	 */
	public PlacelistUpdateDTO() {
		super();
	}

	/* Getter / Setter */

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}
}
