package fr.stp_ws.domain.model.dto.resource.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Count DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CountDTO {

	private Integer count;

	/**
	 * Constructor
	 */
	public CountDTO() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param count Integer
	 */
	public CountDTO(Integer count) {
		this();
		this.count = count;
	}

	/* Getter / Setter */

	public Integer getCount() {
		return count;
	}

	public void setCount(Integer count) {
		this.count = count;
	}
}
