package fr.stp_ws.domain.model.dto.resource.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Place update DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlaceUpdateDTO extends PlaceCreateDTO {

	private Integer id;

	/**
	 * Constructor
	 */
	public PlaceUpdateDTO() {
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
