package fr.stp_ws.data.model;

import java.sql.Timestamp;
import java.util.List;

import fr.stp_ws.domain.model.miscellaneous.EntityType;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Tourist office placelist model
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Entity
@Table(name = "placelists_tourist")
public class PlacelistTourist extends Placelist {

	// Placelist legacy

	/**
	 * Constructor
	 */
	public PlacelistTourist() {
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
	public PlacelistTourist(Integer id, User owner, Boolean visibility, EntityType type, Integer totalComments,
			Float rating, Integer totalPlaces, String title, String description, Timestamp creationDate,
			Timestamp lastUpdate, List<Place> places, List<CommentPlacelist> comments) {
		super(id, owner, visibility, type, totalComments, rating, totalPlaces, title, description, creationDate,
				lastUpdate, places, comments);
	}
}
