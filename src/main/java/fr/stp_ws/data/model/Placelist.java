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
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Placelist abstract model
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "placelists")
public abstract class Placelist extends fr.stp_ws.data.model.Entity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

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

	@Column(name = "total_places", nullable = false)
	private Integer totalPlaces;

	@Column(name = "title", length = 30, nullable = false)
	private String title;

	@Column(name = "description", length = 1000, nullable = true)
	private String description;

	@Column(name = "creation_date", nullable = false)
	private Timestamp creationDate;

	@Column(name = "last_update", nullable = false)
	private Timestamp lastUpdate;

	@ManyToMany
	@JoinTable(name = "placelists_places", joinColumns = @JoinColumn(name = "placelist_id"), inverseJoinColumns = @JoinColumn(name = "place_id"))
	private List<Place> places;

	@OneToMany(mappedBy = "placelist", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private List<CommentPlacelist> comments = new ArrayList<>();

	/**
	 * Constructor
	 */
	public Placelist() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param id            Integer
	 * @param owner         User
	 * @param visibility    Boolean
	 * @param type          EntityType
	 * @param totalComments Integer
	 * @param rating        Float
	 * @param totalPlaces   Integer
	 * @param title         String
	 * @param description   String
	 * @param creationDate  Timestamp
	 * @param lastUpdate    Timestamp
	 * @param places        List<Place>
	 * @param comments      List<CommentPlacelist>
	 */
	public Placelist(Integer id, User owner, Boolean visibility, EntityType type, Integer totalComments, Float rating,
			Integer totalPlaces, String title, String description, Timestamp creationDate, Timestamp lastUpdate,
			List<Place> places, List<CommentPlacelist> comments) {
		this();
		this.id = id;
		this.owner = owner;
		this.visibility = visibility;
		this.type = type;
		this.totalComments = totalComments;
		this.rating = rating;
		this.totalPlaces = totalPlaces;
		this.title = title;
		this.description = description;
		this.creationDate = creationDate;
		this.lastUpdate = lastUpdate;
		this.places = places;
		this.comments = comments;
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
		Placelist that = (Placelist) object;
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

	public List<Place> getPlaces() {
		return places;
	}

	public void setPlaces(List<Place> places) {
		this.places = places;
	}

	public List<CommentPlacelist> getComments() {
		return comments;
	}

	public void setComments(List<CommentPlacelist> comments) {
		this.comments = comments;
	}
}
