package fr.stp_ws.domain.model.dto.resource.response;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Photo DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PhotoDTO {

	private Integer id;
	private Integer placeId;
	private String url;
	private String description;
	private Timestamp uploadDate;

	/**
	 * Constructor
	 */
	public PhotoDTO() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param id          Integer
	 * @param placeId     Integer
	 * @param url         String
	 * @param description String
	 * @param uploadDate  Timestamp
	 */
	public PhotoDTO(Integer id, Integer placeId, String url, String description, Timestamp uploadDate) {
		this();
		this.id = id;
		this.placeId = placeId;
		this.url = url;
		this.description = description;
		this.uploadDate = uploadDate;
	}

	/* Getters / Setters */

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getPlaceId() {
		return placeId;
	}

	public void setPlaceId(Integer placeId) {
		this.placeId = placeId;
	}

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

	public Timestamp getUploadDate() {
		return uploadDate;
	}

	public void setUploadDate(Timestamp uploadDate) {
		this.uploadDate = uploadDate;
	}
}
