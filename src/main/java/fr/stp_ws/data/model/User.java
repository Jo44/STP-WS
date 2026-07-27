package fr.stp_ws.data.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * User model
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Entity
@Table(name = "users")
public class User extends fr.stp_ws.data.model.Entity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "name", length = 30, nullable = false)
	private String name;

	@Column(name = "email", length = 100, nullable = false)
	private String email;

	@Column(name = "tourist", nullable = false)
	private Boolean tourist;

	@Column(name = "google", nullable = false)
	private Boolean google;

	@Column(name = "secret", length = 100, nullable = false)
	private String secret;

	@Column(name = "refresh_token", length = 100, nullable = true)
	private String refreshToken;

	@Column(name = "refresh_token_expiry", nullable = true)
	private Timestamp refreshTokenExpiry;

	@Column(name = "creation_date", nullable = false)
	private Timestamp creationDate;

	@Column(name = "last_update", nullable = false)
	private Timestamp lastUpdate;

	@OneToMany(mappedBy = "owner", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Place> places = new ArrayList<>();

	@OneToMany(mappedBy = "owner", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Placelist> placelists = new ArrayList<>();

	@OneToMany(mappedBy = "owner", fetch = FetchType.LAZY)
	private List<Comment> comments = new ArrayList<>();

	/**
	 * Constructor
	 */
	public User() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param id                 Integer
	 * @param name               String
	 * @param email              String
	 * @param tourist            Boolean
	 * @param google             Boolean
	 * @param secret             String
	 * @param refreshToken       String
	 * @param refreshTokenExpiry Timestamp
	 * @param creationDate       Timestamp
	 * @param lastUpdate         Timestamp
	 * @param places             List<Place>
	 * @param placelists         List<Placelist>
	 * @param comments           List<Comment>
	 */
	public User(Integer id, String name, String email, Boolean tourist, Boolean google, String secret,
			String refreshToken, Timestamp refreshTokenExpiry, Timestamp creationDate, Timestamp lastUpdate,
			List<Place> places, List<Placelist> placelists, List<Comment> comments) {
		this();
		this.id = id;
		this.name = name;
		this.email = email;
		this.tourist = tourist;
		this.google = google;
		this.secret = secret;
		this.refreshToken = refreshToken;
		this.refreshTokenExpiry = refreshTokenExpiry;
		this.creationDate = creationDate;
		this.lastUpdate = lastUpdate;
		this.places = places;
		this.placelists = placelists;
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
		User that = (User) object;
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Boolean getTourist() {
		return tourist;
	}

	public void setTourist(Boolean tourist) {
		this.tourist = tourist;
	}

	public Boolean getGoogle() {
		return google;
	}

	public void setGoogle(Boolean google) {
		this.google = google;
	}

	public String getSecret() {
		return secret;
	}

	public void setSecret(String secret) {
		this.secret = secret;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	public Timestamp getRefreshTokenExpiry() {
		return refreshTokenExpiry;
	}

	public void setRefreshTokenExpiry(Timestamp refreshTokenExpiry) {
		this.refreshTokenExpiry = refreshTokenExpiry;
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

	public List<Placelist> getPlacelists() {
		return placelists;
	}

	public void setPlacelists(List<Placelist> placelists) {
		this.placelists = placelists;
	}

	public List<Comment> getComments() {
		return comments;
	}

	public void setComments(List<Comment> comments) {
		this.comments = comments;
	}
}
