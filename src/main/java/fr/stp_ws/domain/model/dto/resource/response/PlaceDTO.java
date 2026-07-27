package fr.stp_ws.domain.model.dto.resource.response;

import java.sql.Timestamp;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;

/**
 * Place DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlaceDTO {

	private Integer id;
	private Double latitude;
	private Double longitude;
	private String owner;
	private Boolean visibility;
	private EntityCategory category;
	private EntityType type;
	private Integer totalComments;
	private Float rating;
	private Integer totalPhotos;
	private String title;
	private String description;
	private String openingHours;
	private Timestamp creationDate;
	private Timestamp lastUpdate;
	private List<CommentDTO> comments;
	private List<PhotoDTO> photos;

	/**
	 * Constructor
	 */
	public PlaceDTO() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param id            Integer
	 * @param latitude      Double
	 * @param longitude     Double
	 * @param owner         String
	 * @param visibility    Boolean
	 * @param category      EntityCategory
	 * @param type          EntityType
	 * @param totalComments Integer
	 * @param rating        Float
	 * @param totalPhotos   Integer
	 * @param title         String
	 * @param description   String
	 * @param openingHours  String
	 * @param creationDate  Timestamp
	 * @param lastUpdate    Timestamp
	 * @param comments      List<CommentDTO>
	 * @param photos        List<PhotoDTO>
	 */
	public PlaceDTO(Integer id, Double latitude, Double longitude, String owner, Boolean visibility,
			EntityCategory category, EntityType type, Integer totalComments, Float rating, Integer totalPhotos,
			String title, String description, String openingHours, Timestamp creationDate, Timestamp lastUpdate,
			List<CommentDTO> comments, List<PhotoDTO> photos) {
		this();
		this.id = id;
		this.latitude = latitude;
		this.longitude = longitude;
		this.owner = owner;
		this.visibility = visibility;
		this.category = category;
		this.type = type;
		this.totalComments = totalComments;
		this.rating = rating;
		this.totalPhotos = totalPhotos;
		this.title = title;
		this.description = description;
		this.openingHours = openingHours;
		this.creationDate = creationDate;
		this.lastUpdate = lastUpdate;
		this.comments = comments;
		this.photos = photos;
	}

	/* Getters / Setters */

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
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

	public Integer getTotalPhotos() {
		return totalPhotos;
	}

	public void setTotalPhotos(Integer totalPhotos) {
		this.totalPhotos = totalPhotos;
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

	public String getOpeningHours() {
		return openingHours;
	}

	public void setOpeningHours(String openingHours) {
		this.openingHours = openingHours;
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

	public List<PhotoDTO> getPhotos() {
		return photos;
	}

	public void setPhotos(List<PhotoDTO> photos) {
		this.photos = photos;
	}
}
