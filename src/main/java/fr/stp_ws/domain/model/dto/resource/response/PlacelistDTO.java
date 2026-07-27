package fr.stp_ws.domain.model.dto.resource.response;

import java.sql.Timestamp;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;

/**
 * Placelist DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlacelistDTO {

	private Integer id;
	private String owner;
	private Boolean visibility;
	private EntityCategory category;
	private EntityType type;
	private Integer totalComments;
	private Float rating;
	private Integer totalPlaces;
	private String title;
	private String description;
	private Timestamp creationDate;
	private Timestamp lastUpdate;
	private List<CommentDTO> comments;
	private List<PlaceDTO> places;

	/**
	 * Constructor
	 */
	public PlacelistDTO() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param id            Integer
	 * @param owner         String
	 * @param visibility    Boolean
	 * @param category      EntityCategory
	 * @param type          EntityType
	 * @param totalComments Integer
	 * @param rating        Float
	 * @param totalPlaces   Integer
	 * @param title         String
	 * @param description   String
	 * @param creationDate  Timestamp
	 * @param lastUpdate    Timestamp
	 * @param comments      List<CommentDTO>
	 * @param places        List<PlaceDTO>
	 */
	public PlacelistDTO(Integer id, String owner, Boolean visibility, EntityCategory category, EntityType type,
			Integer totalComments, Float rating, Integer totalPlaces, String title, String description,
			Timestamp creationDate, Timestamp lastUpdate, List<CommentDTO> comments, List<PlaceDTO> places) {
		this();
		this.id = id;
		this.owner = owner;
		this.visibility = visibility;
		this.category = category;
		this.type = type;
		this.totalComments = totalComments;
		this.rating = rating;
		this.totalPlaces = totalPlaces;
		this.title = title;
		this.description = description;
		this.creationDate = creationDate;
		this.lastUpdate = lastUpdate;
		this.comments = comments;
		this.places = places;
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

	public Boolean getVisibility() {
		return visibility;
	}

	public void setVisibility(Boolean visibility) {
		this.visibility = visibility;
	}

	public EntityCategory getCategory() {
		return category;
	}

	public void setCategory(EntityCategory category) {
		this.category = category;
	}

	public EntityType getType() {
		return type;
	}

	public void setType(EntityType type) {
		this.type = type;
	}

	public Integer getTotalComments() {
		return totalComments;
	}

	public void setTotalComments(Integer totalComments) {
		this.totalComments = totalComments;
	}

	public Float getRating() {
		return rating;
	}

	public void setRating(Float rating) {
		this.rating = rating;
	}

	public Integer getTotalPlaces() {
		return totalPlaces;
	}

	public void setTotalPlaces(Integer totalPlaces) {
		this.totalPlaces = totalPlaces;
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

	public Timestamp getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(Timestamp creationDate) {
		this.creationDate = creationDate;
	}

	public Timestamp getLastUpdate() {
		return lastUpdate;
	}

	public void setLastUpdate(Timestamp lastUpdate) {
		this.lastUpdate = lastUpdate;
	}

	public List<CommentDTO> getComments() {
		return comments;
	}

	public void setComments(List<CommentDTO> comments) {
		this.comments = comments;
	}

	public List<PlaceDTO> getPlaces() {
		return places;
	}

	public void setPlaces(List<PlaceDTO> places) {
		this.places = places;
	}
}
