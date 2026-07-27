package fr.stp_ws.application.service;

import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.config.ILimitsProvider;
import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.AlreadyCommentedPlaceException;
import fr.stp_ws.domain.exception.MaxPhotoException;
import fr.stp_ws.domain.exception.MaxPlaceException;
import fr.stp_ws.domain.exception.RestrictedAccessException;
import jakarta.inject.Inject;

/**
 * Place service
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PlaceService {

	private static final Logger LOGGER = LogManager.getLogger(PlaceService.class);
	private final int userMaxPlaces;
	private final int touristMaxPlaces;
	private final int userMaxPhotosPerPlace;
	private final int touristMaxPhotosPerPlace;

	/**
	 * Constructor
	 *
	 * @param limitsProvider ILimitsProvider
	 */
	@Inject
	public PlaceService(ILimitsProvider limitsProvider) {
		// Load user / tourist office limits
		userMaxPlaces = limitsProvider.getUserMaxPlaces();
		touristMaxPlaces = limitsProvider.getTouristMaxPlaces();
		userMaxPhotosPerPlace = limitsProvider.getUserMaxPhotosPerPlace();
		touristMaxPhotosPerPlace = limitsProvider.getTouristMaxPhotosPerPlace();
	}

	/**
	 * Check if the user is the owner of the place
	 *
	 * @param user  User
	 * @param place Place
	 * @return Boolean
	 */
	public Boolean isOwner(User user, Place place) {
		LOGGER.debug("Checking place ownership");
		return Objects.equals(place.getOwner().getId(), user.getId());
	}

	/**
	 * Check if the place is visible
	 *
	 * @param place Place
	 * @return Boolean
	 */
	public Boolean isVisible(Place place) {
		LOGGER.debug("Checking place visibility");
		return place.getVisibility();
	}

	/**
	 * Check if the user can get the place
	 *
	 * @param user  User
	 * @param place Place
	 * @throws RestrictedAccessException
	 */
	public void canGet(User user, Place place) throws RestrictedAccessException {
		LOGGER.debug("Checking place access");
		// Check if the user is the owner of the place or if the place is visible
		if (!isOwner(user, place) && !isVisible(place)) {
			throw new RestrictedAccessException("You do not have access to this place");
		}
	}

	/**
	 * Check if the user can add the place
	 *
	 * @param user              User
	 * @param place             Place
	 * @param currentPlaceCount Integer
	 * @throws MaxPlaceException
	 * @throws RestrictedAccessException
	 */
	public void canAdd(User user, Place place, Integer currentPlaceCount)
			throws MaxPlaceException, RestrictedAccessException {
		LOGGER.debug("Checking place creation permission");
		// Check if the user has reached the maximum number of places
		int maxPlaces = user.getTourist() ? touristMaxPlaces : userMaxPlaces;
		if (currentPlaceCount >= maxPlaces) {
			throw new MaxPlaceException("You have reached the maximum number of places (" + maxPlaces + ")");
		}
		// Check if the user is the owner of the place
		if (!isOwner(user, place)) {
			throw new RestrictedAccessException("Only owner can add this place");
		}
	}

	/**
	 * Check if the user can update the place
	 *
	 * @param user  User
	 * @param place Place
	 * @throws RestrictedAccessException
	 */
	public void canUpdate(User user, Place place) throws RestrictedAccessException {
		LOGGER.debug("Checking place update permission");
		// Check if the user is the owner of the place
		if (!isOwner(user, place)) {
			throw new RestrictedAccessException("Only owner can update this place");
		}
	}

	/**
	 * Check if the user can delete the place
	 *
	 * @param user  User
	 * @param place Place
	 * @throws RestrictedAccessException
	 */
	public void canDelete(User user, Place place) throws RestrictedAccessException {
		LOGGER.debug("Checking place deletion permission");
		// Check if the user is the owner of the place
		if (!isOwner(user, place)) {
			throw new RestrictedAccessException("Only owner can delete this place");
		}
	}

	/**
	 * Check if the user can add the comment to the place
	 *
	 * @param user              User
	 * @param place             Place
	 * @param hasCommentedPlace Boolean
	 * @throws AlreadyCommentedPlaceException
	 * @throws RestrictedAccessException
	 */
	public void canAddComment(User user, Place place, Boolean hasCommentedPlace)
			throws AlreadyCommentedPlaceException, RestrictedAccessException {
		LOGGER.debug("Checking comment creation permission");
		// Check if the user is the owner of the place or if the place is visible
		if (!isOwner(user, place) && !isVisible(place)) {
			throw new RestrictedAccessException("You do not have access to this place");
		}
		// Check if the user has already commented the place
		if (Boolean.TRUE.equals(hasCommentedPlace)) {
			throw new AlreadyCommentedPlaceException("You have already commented this place");
		}
	}

	/**
	 * Check if the user can delete the comment from the place
	 *
	 * @param user    User
	 * @param place   Place
	 * @param comment Comment
	 * @throws RestrictedAccessException
	 */
	public void canDeleteComment(User user, Place place, Comment comment) throws RestrictedAccessException {
		LOGGER.debug("Checking comment deletion permission");
		// Check if the user is the owner of the place or if the place is visible
		if (!isOwner(user, place) && !isVisible(place)) {
			throw new RestrictedAccessException("You do not have access to this place");
		}
		// Check if the user is the owner of the comment
		if (!comment.getOwner().equals(user)) {
			throw new RestrictedAccessException("You cannot delete this comment");
		}
	}

	/**
	 * Check if the user can add the photo to the place
	 *
	 * @param user              User
	 * @param place             Place
	 * @param currentPhotoCount Integer
	 * @throws MaxPhotoException
	 * @throws RestrictedAccessException
	 */
	public void canAddPhoto(User user, Place place, Integer currentPhotoCount)
			throws MaxPhotoException, RestrictedAccessException {
		LOGGER.debug("Checking photo creation permission");
		// Check if the user is the owner of the place
		if (!isOwner(user, place)) {
			throw new RestrictedAccessException("Only owner can add the photo to this place");
		}
		// Check if the place has reached the maximum number of photos
		int maxPhotos = user.getTourist() ? touristMaxPhotosPerPlace : userMaxPhotosPerPlace;
		if (currentPhotoCount >= maxPhotos) {
			throw new MaxPhotoException("This place has reached the maximum number of photos (" + maxPhotos + ")");
		}
	}

	/**
	 * Check if the user can delete the photo from the place
	 *
	 * @param user  User
	 * @param place Place
	 * @throws RestrictedAccessException
	 */
	public void canDeletePhoto(User user, Place place) throws RestrictedAccessException {
		LOGGER.debug("Checking photo deletion permission");
		// Check if the user is the owner of the place
		if (!isOwner(user, place)) {
			throw new RestrictedAccessException("Only owner can delete the photo from this place");
		}
	}
}
