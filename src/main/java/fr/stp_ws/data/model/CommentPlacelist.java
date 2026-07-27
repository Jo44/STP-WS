package fr.stp_ws.data.model;

import java.sql.Timestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Placelist comment model
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Entity
@Table(name = "comments_placelist")
public class CommentPlacelist extends Comment {

	// Comment legacy

	@ManyToOne
	@JoinColumn(name = "placelist_id", nullable = false)
	private Placelist placelist;

	/**
	 * Constructor
	 */
	public CommentPlacelist() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param id           Integer
	 * @param owner        User
	 * @param rating       Float
	 * @param message      String
	 * @param creationDate Timestamp
	 * @param lastUpdate   Timestamp
	 * @param placelist    Placelist
	 */
	public CommentPlacelist(Integer id, User owner, Float rating, String message, Timestamp creationDate,
			Timestamp lastUpdate, Placelist placelist) {
		super(id, owner, rating, message, creationDate, lastUpdate);
		this.placelist = placelist;
	}

	/* Getter / Setter */

	public Placelist getPlacelist() {
		return placelist;
	}

	public void setPlacelist(Placelist placelist) {
		this.placelist = placelist;
	}
}
