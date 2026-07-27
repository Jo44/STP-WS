package fr.stp_ws.data.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.query.Query;

import fr.stp_ws.application.repository.IPhotoRepo;
import fr.stp_ws.config.Hibernate;
import fr.stp_ws.config.Settings;
import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.service.LoadingService;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.NotExistPhotoException;
import fr.stp_ws.domain.exception.TechnicalException;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;

/**
 * Photo repository implementation
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PhotoRepo implements IPhotoRepo {

	private static final Logger LOGGER = LogManager.getLogger(PhotoRepo.class);
	private final Hibernate hibernate;
	private final LoadingService loadingService;
	private final String getAll;
	private final String getOne;
	private final String count;

	/**
	 * Constructor
	 *
	 * @param hibernate      Hibernate
	 * @param loadingService LoadingService
	 * @param settings       Settings
	 */
	@Inject
	public PhotoRepo(Hibernate hibernate, LoadingService loadingService, Settings settings) {
		super();
		this.hibernate = hibernate;
		this.loadingService = loadingService;
		// Load SQL requests from settings
		getAll = settings.getString("sql.photo.get.all");
		getOne = settings.getString("sql.photo.get.one");
		count = settings.getString("sql.photo.count");
	}

	/* Photo - Get */

	/**
	 * Get all photos
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return List<Photo>
	 * @throws TechnicalException
	 */
	@Override
	public List<Photo> getAll(Integer placeId, Integer owner) throws TechnicalException {
		List<Photo> photos = new ArrayList<>();
		Session session = hibernate.openSession();
		try {
			// Create query
			Query<Photo> query = session.createQuery(getAll, Photo.class);
			query.setParameter("id", placeId);
			query.setParameter("owner", owner);
			// Retrieve photos
			List<Photo> photosResult = query.getResultList();
			// Load associations for each photo
			for (Photo photo : photosResult) {
				loadingService.loadPhotoAssociations(photo);
			}
			// Add photos
			photos.addAll(photosResult);
			// Sort photos
			photos.sort(Comparator.comparing(Photo::getUploadDate).reversed());
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Photos retrieved successfully");
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while retrieving photos : {}", pex.getMessage());
			throw new TechnicalException("Unable to get photos");
		}
		return photos;
	}

	/**
	 * Get a photo
	 *
	 * @param photoId Integer
	 * @param placeId Integer
	 * @return Photo
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public Photo get(Integer photoId, Integer placeId) throws FunctionalException, TechnicalException {
		Photo photo = null;
		Session session = hibernate.openSession();
		try {
			// Retrieve photo
			photo = getScopedPhoto(session, photoId, placeId);
			// Load associations of photo
			loadingService.loadPhotoAssociations(photo);
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Photo retrieved successfully");
		} catch (FunctionalException fex) {
			hibernate.rollback(session);
			LOGGER.error("Error while retrieving photo : {}", fex.getMessage());
			throw fex;
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while retrieving photo : {}", pex.getMessage());
			throw new TechnicalException("Unable to get photo");
		}
		return photo;
	}

	/**
	 * Get a scoped photo from its parent place
	 *
	 * @param session Session
	 * @param photoId Integer
	 * @param placeId Integer
	 * @return Photo
	 * @throws NotExistPhotoException
	 */
	private Photo getScopedPhoto(Session session, Integer photoId, Integer placeId) throws NotExistPhotoException {
		Photo photo = null;
		// Create query
		Query<Photo> query = session.createQuery(getOne, Photo.class);
		query.setParameter("placeId", placeId);
		query.setParameter("photoId", photoId);
		// Retrieve photos
		List<Photo> photos = query.getResultList();
		// Check if the photo exists
		if (photos.isEmpty()) {
			throw new NotExistPhotoException("Photo does not exist");
		}
		// Return the photo
		photo = photos.get(0);
		return photo;
	}

	/* Photo - Add / Delete */

	/**
	 * Add a photo
	 *
	 * @param photo Photo
	 * @return Photo
	 * @throws TechnicalException
	 */
	@Override
	public Photo add(Photo photo) throws TechnicalException {
		Photo addedPhoto = photo;
		Session session = hibernate.openSession();
		try {
			// Retrieve the managed place
			Place place = session.find(Place.class, photo.getPlace().getId());
			if (place == null) {
				throw new PersistenceException("Place does not exist");
			}
			// Update place photo count
			Integer totalPhotos = place.getTotalPhotos() != null ? place.getTotalPhotos() : 0;
			place.setTotalPhotos(totalPhotos + 1);
			addedPhoto.setPlace(place);
			// Save photo
			session.persist(addedPhoto);
			// Load associations of photo
			loadingService.loadPhotoAssociations(addedPhoto);
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Photo added successfully");
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while adding photo : {}", pex.getMessage());
			throw new TechnicalException("Unable to add photo");
		}
		return addedPhoto;
	}

	/**
	 * Delete a photo
	 *
	 * @param photoId Integer
	 * @param placeId Integer
	 * @return Photo
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public Photo delete(Integer photoId, Integer placeId) throws FunctionalException, TechnicalException {
		Photo deletedPhoto = null;
		Session session = hibernate.openSession();
		try {
			// Retrieve photo
			Photo photo = getScopedPhoto(session, photoId, placeId);
			// Update place photo count
			Place place = photo.getPlace();
			Integer totalPhotos = place.getTotalPhotos() != null ? place.getTotalPhotos() : 0;
			place.setTotalPhotos(Math.max(0, totalPhotos - 1));
			// Delete photo
			deletedPhoto = photo;
			session.remove(photo);
			// Load associations of photo
			loadingService.loadPhotoAssociations(deletedPhoto);
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Photo deleted successfully");
		} catch (FunctionalException fex) {
			hibernate.rollback(session);
			LOGGER.error("Error while deleting photo : {}", fex.getMessage());
			throw fex;
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while deleting photo : {}", pex.getMessage());
			throw new TechnicalException("Unable to delete photo");
		}
		return deletedPhoto;
	}

	/* Photo - Count */

	/**
	 * Count the number of photos for a place
	 *
	 * @param placeId Integer
	 * @return Integer
	 * @throws TechnicalException
	 */
	@Override
	public Integer count(Integer placeId) throws TechnicalException {
		Integer result = 0;
		Session session = hibernate.openSession();
		try {
			// Create query
			Query<Long> query = session.createQuery(count, Long.class);
			query.setParameter("id", placeId);
			Long countResult = query.getSingleResult();
			// Define result
			result = countResult != null ? countResult.intValue() : 0;
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Counted photos successfully");
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while counting photos : {}", pex.getMessage());
			throw new TechnicalException("Unable to count photos");
		}
		return result;
	}
}
