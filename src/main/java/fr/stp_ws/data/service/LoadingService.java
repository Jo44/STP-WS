package fr.stp_ws.data.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Hibernate;

import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;

/**
 * Loading service (Hibernate lazy associations)
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class LoadingService {

	private static final Logger LOGGER = LogManager.getLogger(LoadingService.class);

	/**
	 * Constructor
	 */
	public LoadingService() {
		super();
	}

	/**
	 * Load place associations (according to the specified modes)
	 *
	 * @param place       Place
	 * @param commentMode CommentMode
	 * @param photoMode   PhotoMode
	 */
	public void loadPlaceAssociations(Place place, CommentMode commentMode, PhotoMode photoMode) {
		LOGGER.debug("Loading place associations");
		// Check if place is not null
		if (place == null) {
			return;
		}
		// Load owner
		loadPlaceOwner(place);
		// Load comments
		if (commentMode != CommentMode.NONE) {
			loadPlaceComments(place);
		}
		// Load photos
		if (photoMode != PhotoMode.NONE) {
			loadPlacePhotos(place);
		}
	}

	/**
	 * Load placelist associations (according to the specified modes)
	 *
	 * @param placelist     Placelist
	 * @param commentMode   CommentMode
	 * @param placelistMode PlacelistMode
	 */
	public void loadPlacelistAssociations(Placelist placelist, CommentMode commentMode, PlacelistMode placelistMode) {
		LOGGER.debug("Loading placelist associations");
		// Check if placelist is not null
		if (placelist == null) {
			return;
		}
		// Load owner
		loadPlacelistOwner(placelist);
		// Load comments
		if (commentMode != CommentMode.NONE) {
			loadPlacelistComments(placelist);
		}
		// Load places
		if (placelistMode == PlacelistMode.WITH_PLACES) {
			loadPlacelistPlaces(placelist);
			if (placelist.getPlaces() != null && !placelist.getPlaces().isEmpty()) {
				for (Place place : placelist.getPlaces()) {
					// Load place associations
					loadPlaceAssociations(place, CommentMode.NONE, PhotoMode.NONE);
				}
			}
		}
	}

	/**
	 * Load comment associations
	 *
	 * @param comment Comment
	 */
	public void loadCommentAssociations(Comment comment) {
		LOGGER.debug("Loading comment associations");
		// Check if comment is not null
		if (comment == null) {
			return;
		}
		// Load owner
		loadCommentOwner(comment);
	}

	/**
	 * Load photo associations
	 *
	 * @param photo Photo
	 */
	public void loadPhotoAssociations(Photo photo) {
		LOGGER.debug("Loading photo associations");
		// Check if photo is not null
		if (photo == null) {
			return;
		}
		// Load place
		loadPhotoPlace(photo);
	}

	/**
	 * Load places from placelist
	 *
	 * @param placelist Placelist
	 */
	private void loadPlacelistPlaces(Placelist placelist) {
		if (placelist != null && !Hibernate.isInitialized(placelist.getPlaces())) {
			Hibernate.initialize(placelist.getPlaces());
		}
	}

	/**
	 * Load place owner
	 *
	 * @param place Place
	 */
	private void loadPlaceOwner(Place place) {
		if (place != null && !Hibernate.isInitialized(place.getOwner())) {
			Hibernate.initialize(place.getOwner());
		}
	}

	/**
	 * Load placelist owner
	 *
	 * @param placelist Placelist
	 */
	private void loadPlacelistOwner(Placelist placelist) {
		if (placelist != null && !Hibernate.isInitialized(placelist.getOwner())) {
			Hibernate.initialize(placelist.getOwner());
		}
	}

	/**
	 * Load comment owner
	 *
	 * @param comment Comment
	 */
	private void loadCommentOwner(Comment comment) {
		if (comment != null && !Hibernate.isInitialized(comment.getOwner())) {
			Hibernate.initialize(comment.getOwner());
		}
	}

	/**
	 * Load comments from place
	 *
	 * @param place Place
	 */
	private void loadPlaceComments(Place place) {
		if (place != null && !Hibernate.isInitialized(place.getComments())) {
			Hibernate.initialize(place.getComments());
		}
	}

	/**
	 * Load comments from placelist
	 *
	 * @param placelist Placelist
	 */
	private void loadPlacelistComments(Placelist placelist) {
		if (placelist != null && !Hibernate.isInitialized(placelist.getComments())) {
			Hibernate.initialize(placelist.getComments());
		}
	}

	/**
	 * Load photos from place
	 *
	 * @param place Place
	 */
	private void loadPlacePhotos(Place place) {
		if (place != null && !Hibernate.isInitialized(place.getPhotos())) {
			Hibernate.initialize(place.getPhotos());
		}
	}

	/**
	 * Load place from photo
	 *
	 * @param photo Photo
	 */
	private void loadPhotoPlace(Photo photo) {
		if (photo != null && !Hibernate.isInitialized(photo.getPlace())) {
			Hibernate.initialize(photo.getPlace());
		}
	}
}
