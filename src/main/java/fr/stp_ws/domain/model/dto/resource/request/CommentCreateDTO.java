package fr.stp_ws.domain.model.dto.resource.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Comment creation DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommentCreateDTO {

	private Float rating;
	private String message;

	/**
	 * Constructor
	 */
	public CommentCreateDTO() {
		super();
	}

	/* Getters / Setters */

	public Float getRating() {
		return rating;
	}

	public void setRating(Float rating) {
		this.rating = rating;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}
