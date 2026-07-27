package fr.stp_ws.domain.model.dto.resource.response;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Comment DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommentDTO {

	private Integer id;
	private String owner;
	private Float rating;
	private String message;
	private Timestamp creationDate;

	/**
	 * Constructor
	 */
	public CommentDTO() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param id           Integer
	 * @param owner        String
	 * @param rating       Float
	 * @param message      String
	 * @param creationDate Timestamp
	 */
	public CommentDTO(Integer id, String owner, Float rating, String message, Timestamp creationDate) {
		this();
		this.id = id;
		this.owner = owner;
		this.rating = rating;
		this.message = message;
		this.creationDate = creationDate;
	}

	/* Getters / Setters */

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getOwner() {
		return owner;
	}

	public void setOwner(String owner) {
		this.owner = owner;
	}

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

	public Timestamp getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(Timestamp creationDate) {
		this.creationDate = creationDate;
	}
}
