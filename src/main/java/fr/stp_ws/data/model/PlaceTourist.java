package fr.stp_ws.data.model;

import java.sql.Timestamp;
import java.util.List;

import fr.stp_ws.domain.model.miscellaneous.EntityType;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Tourist office place model
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Entity
@Table(name = "places_tourist")
public class PlaceTourist extends Place {

	// Place legacy

	/**
	 * Constructor
	 */
	public PlaceTourist() {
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
	public PlaceTourist(Integer id, Double latitude, Double longitude, User owner, Boolean visibility, EntityType type,
			Integer totalComments, Float rating, Integer totalPhotos, String title, String description,
			String openingHours, Timestamp creationDate, Timestamp lastUpdate, List<Placelist> placelists,
			List<CommentPlace> comments, List<Photo> photos) {
		super(id, latitude, longitude, owner, visibility, type, totalComments, rating, totalPhotos, title, description,
				openingHours, creationDate, lastUpdate, placelists, comments, photos);
	}
}
