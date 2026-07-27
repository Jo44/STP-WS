package fr.stp_ws.data.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import fr.stp_ws.domain.model.miscellaneous.EntityType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Place abstract model
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "places")
public abstract class Place extends fr.stp_ws.data.model.Entity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "latitude", nullable = false)
	private Double latitude;

	@Column(name = "longitude", nullable = false)
	private Double longitude;

	@ManyToOne
	@JoinColumn(name = "owner", nullable = false)
	private User owner;

	@Column(name = "visibility", nullable = false)
	private Boolean visibility;

	@Column(name = "type", nullable = false)
	private EntityType type;

	@Column(name = "total_comments", nullable = false)
	private Integer totalComments;

	@Column(name = "rating", nullable = true)
	private Float rating;

	@Column(name = "total_photos", nullable = false)
	private Integer totalPhotos;

	@Column(name = "title", length = 30, nullable = false)
	private String title;

	@Column(name = "description", length = 1000, nullable = true)
	private String description;

	@Column(name = "opening_hours", length = 30, nullable = false)
	private String openingHours;

	@Column(name = "creation_date", nullable = false)
	private Timestamp creationDate;

	@Column(name = "last_update", nullable = false)
	private Timestamp lastUpdate;

	@ManyToMany(mappedBy = "places", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	private List<Placelist> placelists;

	@OneToMany(mappedBy = "place", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private List<CommentPlace> comments = new ArrayList<>();

	@OneToMany(mappedBy = "place", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Photo> photos = new ArrayList<>();

	/**
	 * Constructor
	 */
	public Place() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param id            Integer
	 * @param latitude      Double
	 * @param longitude     Double
	 * @param owner         User
	 * @param visibility    Boolean
	 * @param type          EntityType
	 * @param totalComments Integer
	 * @param rating        Float
	 * @param totalPhotos   Integer
	 * @param title         String
	 * @param description   String
	 * @param openingHours  String
	 * @param creationDate  Timestamp
	 * @param lastUpdate    Timestamp
	 * @param placelists    List<Placelist>
	 * @param comments      List<CommentPlace>
	 * @param photos        List<Photo>
	 */
	public Place(Integer id, Double latitude, Double longitude, User owner, Boolean visibility, EntityType type,
			Integer totalComments, Float rating, Integer totalPhotos, String title, String description,
			String openingHours, Timestamp creationDate, Timestamp lastUpdate, List<Placelist> placelists,
			List<CommentPlace> comments, List<Photo> photos) {
		this();
		this.id = id;
		this.latitude = latitude;
		this.longitude = longitude;
		this.owner = owner;
		this.visibility = visibility;
		this.type = type;
		this.totalComments = totalComments;
		this.rating = rating;
		this.totalPhotos = totalPhotos;
		this.title = title;
		this.description = description;
		this.openingHours = openingHours;
		this.creationDate = creationDate;
		this.lastUpdate = lastUpdate;
		this.placelists = placelists;
		this.comments = comments;
		this.photos = photos;
	}

	/**
	 * Equals
	 *
	 * @param object Object
	 * @return boolean
	 */
	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}
		if (object == null || getClass() != object.getClass()) {
			return false;
		}
		Place that = (Place) object;
		return id != null && id.equals(that.id);
	}

	/**
	 * Hash code
	 *
	 * @return int
	 */
	@Override
	public int hashCode() {
		return Objects.hash(id);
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

	public User getOwner() {
		return owner;
	}

	public void setOwner(User owner) {
		this.owner = owner;
	}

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

	public List<Placelist> getPlacelists() {
		return placelists;
	}

	public void setPlacelists(List<Placelist> placelists) {
		this.placelists = placelists;
	}

	public List<CommentPlace> getComments() {
		return comments;
	}

	public void setComments(List<CommentPlace> comments) {
		this.comments = comments;
	}

	public List<Photo> getPhotos() {
		return photos;
	}

	public void setPhotos(List<Photo> photos) {
		this.photos = photos;
	}
}
