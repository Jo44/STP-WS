package fr.stp_ws.application.usecase.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.mapper.CommentMapper;
import fr.stp_ws.application.mapper.CountMapper;
import fr.stp_ws.application.mapper.PhotoMapper;
import fr.stp_ws.application.mapper.PlaceMapper;
import fr.stp_ws.application.repository.ICommentRepo;
import fr.stp_ws.application.repository.IPhotoRepo;
import fr.stp_ws.application.repository.IPlaceRepo;
import fr.stp_ws.application.repository.IUserRepo;
import fr.stp_ws.application.service.PlaceService;
import fr.stp_ws.application.usecase.inter.IPlaceUC;
import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.CountDTO;
import fr.stp_ws.domain.model.dto.resource.response.PhotoDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import jakarta.inject.Inject;

/**
 * Place use-cases implementation
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PlaceUC implements IPlaceUC {

	private static final Logger LOGGER = LogManager.getLogger(PlaceUC.class);
	private final IUserRepo userRepo;
	private final IPlaceRepo placeRepo;
	private final ICommentRepo commentRepo;
	private final IPhotoRepo photoRepo;
	private final PlaceService placeService;
	private final PlaceMapper placeMapper;
	private final CommentMapper commentMapper;
	private final PhotoMapper photoMapper;
	private final CountMapper countMapper;

	/**
	 * Constructor
	 *
	 * @param userRepo      IUserRepo
	 * @param placeRepo     IPlaceRepo
	 * @param commentRepo   ICommentRepo
	 * @param photoRepo     IPhotoRepo
	 * @param placeService  PlaceService
	 * @param placeMapper   PlaceMapper
	 * @param commentMapper CommentMapper
	 * @param photoMapper   PhotoMapper
	 * @param countMapper   CountMapper
	 */
	@Inject
	public PlaceUC(IUserRepo userRepo, IPlaceRepo placeRepo, ICommentRepo commentRepo, IPhotoRepo photoRepo,
			PlaceService placeService, PlaceMapper placeMapper, CommentMapper commentMapper, PhotoMapper photoMapper,
			CountMapper countMapper) {
		super();
		this.userRepo = userRepo;
		this.placeRepo = placeRepo;
		this.commentRepo = commentRepo;
		this.photoRepo = photoRepo;
		this.placeService = placeService;
		this.placeMapper = placeMapper;
		this.commentMapper = commentMapper;
		this.photoMapper = photoMapper;
		this.countMapper = countMapper;
	}

	/* Place - Get / Count */

	/**
	 * Get all places (according to the parameters)
	 *
	 * @param mine     Boolean
	 * @param owner    Integer
	 * @param category EntityCategory
	 * @param type     EntityType
	 * @param fromLat  Double
	 * @param toLat    Double
	 * @param fromLong Double
	 * @param toLong   Double
	 * @return List<PlaceDTO>
	 * @throws TechnicalException
	 */
	@Override
	public List<PlaceDTO> getAll(Boolean mine, Integer owner, EntityCategory category, EntityType type, Double fromLat,
			Double toLat, Double fromLong, Double toLong) throws TechnicalException {
		LOGGER.debug("Retrieving all places");
		List<Place> places = null;
		// Based on the category
		switch (category) {
			// Retrieve all places (User and Tourist)
			case ALL -> {
				List<Place> placesUser = placeRepo.getAll(mine, owner, EntityCategory.USER, type, fromLat, toLat,
						fromLong, toLong);
				List<Place> placesTourist = placeRepo.getAll(mine, owner, EntityCategory.TOURIST, type, fromLat, toLat,
						fromLong, toLong);
				placesUser.addAll(placesTourist);
				places = placesUser;
			}
			// Retrieve all places (User)
			case USER -> {
				places = placeRepo.getAll(mine, owner, EntityCategory.USER, type, fromLat, toLat, fromLong, toLong);
			}
			// Retrieve all places (Tourist)
			case TOURIST -> {
				places = placeRepo.getAll(mine, owner, EntityCategory.TOURIST, type, fromLat, toLat, fromLong, toLong);
			}
		}
		// Map places to DTOs
		return placeMapper.toBasicDTOs(places);
	}

	/**
	 * Get the place (according to the parameters)
	 *
	 * @param placeId     Integer
	 * @param owner       Integer
	 * @param commentMode CommentMode
	 * @param photoMode   PhotoMode
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlaceDTO get(Integer placeId, Integer owner, CommentMode commentMode, PhotoMode photoMode)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Retrieving the place");
		// Retrieve place
		Place place = placeRepo.get(placeId, commentMode, photoMode);
		// Retrieve user
		User user = userRepo.getById(owner);
		// Check permission
		placeService.canGet(user, place);
		// Map place to DTO
		return placeMapper.toFullDTO(place, commentMode, photoMode);
	}

	/**
	 * Count owner places
	 *
	 * @param owner Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CountDTO countOwnerPlaces(Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Counting owner places");
		// Retrieve current places count
		Integer currentPlacesCount = placeRepo.count(owner);
		// Map count to DTO
		return countMapper.toDTO(currentPlacesCount);
	}

	/* Place - Add / Update / Delete */

	/**
	 * Add the place
	 *
	 * @param placeDTO PlaceCreateDTO
	 * @param owner    Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlaceDTO add(PlaceCreateDTO placeDTO, Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Adding the place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Map DTO to place
		Place place = placeMapper.toEntity(placeDTO, user);
		// Retrieve current place count of the user
		Integer currentPlaceCount = placeRepo.count(owner);
		// Check permission
		placeService.canAdd(user, place, currentPlaceCount);
		// Add place
		Place addedPlace = placeRepo.add(place);
		// Map place to DTO
		return placeMapper.toBasicDTO(addedPlace);
	}

	/**
	 * Update the place
	 *
	 * @param placeDTO PlaceUpdateDTO
	 * @param owner    Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlaceDTO update(PlaceUpdateDTO placeDTO, Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Updating the place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve existing place
		Place existingPlace = placeRepo.get(placeDTO.getId(), CommentMode.NONE, PhotoMode.NONE);
		// Check permission
		placeService.canUpdate(user, existingPlace);
		// Modify place
		placeMapper.applyUpdate(placeDTO, existingPlace);
		// Update place
		Place updatedPlace = placeRepo.update(existingPlace);
		// Map place to DTO
		return placeMapper.toBasicDTO(updatedPlace);
	}

	/**
	 * Delete the place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlaceDTO delete(Integer placeId, Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Deleting the place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Check permission
		placeService.canDelete(user, existingPlace);
		// Delete place
		Place deletedPlace = placeRepo.delete(existingPlace.getId());
		// Map place to DTO
		return placeMapper.toBasicDTO(deletedPlace);
	}

	/* Comment - Get / Count / Add / Delete */

	/**
	 * Get all comments into place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return List<CommentDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public List<CommentDTO> getComments(Integer placeId, Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Retrieving all comments into place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Check permission
		placeService.canGet(user, existingPlace);
		// Retrieve all comments
		List<Comment> comments = commentRepo.getAll(placeId, owner, Place.class);
		// Map comments to DTOs
		return commentMapper.toDTOs(comments);
	}

	/**
	 * Count owner comment into place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CountDTO countOwnerComment(Integer placeId, Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Counting owner comment into place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Check permission
		placeService.canGet(user, existingPlace);
		// Retrieve all comments
		List<Comment> comments = commentRepo.getAll(placeId, owner, Place.class);
		// Retrieve current owner comment count
		Integer currentCommentCount = Math.toIntExact(comments.stream().filter(comment -> comment.getOwner() != null)
				.filter(comment -> owner.equals(comment.getOwner().getId())).count());
		// Map count to DTO
		return countMapper.toDTO(currentCommentCount);
	}

	/**
	 * Add the comment to the place
	 *
	 * @param placeId    Integer
	 * @param commentDTO CommentCreateDTO
	 * @param owner      Integer
	 * @return CommentDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CommentDTO addComment(Integer placeId, CommentCreateDTO commentDTO, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Adding the comment to the place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Check if the user has already commented the place
		Boolean hasCommentedPlace = commentRepo.hasCommented(placeId, owner, Place.class);
		// Check permission
		placeService.canAddComment(user, existingPlace, hasCommentedPlace);
		// Map DTO to comment
		CommentPlace comment = (CommentPlace) commentMapper.toEntity(commentDTO, user, existingPlace, Place.class);
		// Add comment
		Comment addedComment = commentRepo.add(placeId, comment, Place.class);
		// Map comment to DTO
		return commentMapper.toDTO(addedComment);
	}

	/**
	 * Delete the comment from the place
	 *
	 * @param placeId   Integer
	 * @param commentId Integer
	 * @param owner     Integer
	 * @return CommentDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CommentDTO deleteComment(Integer placeId, Integer commentId, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Deleting the comment from the place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Retrieve comment
		Comment existingComment = commentRepo.get(commentId, placeId, Place.class);
		// Check permission
		placeService.canDeleteComment(user, existingPlace, existingComment);
		// Delete comment
		CommentPlace deletedComment = (CommentPlace) commentRepo.delete(existingComment.getId(), placeId, Place.class);
		// Map comment to DTO
		return commentMapper.toDTO(deletedComment);
	}

	/* Photo - Get / Count / Add / Delete */

	/**
	 * Get all photos into place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return List<PhotoDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public List<PhotoDTO> getPhotos(Integer placeId, Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Retrieving all photos into place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Check permission
		placeService.canGet(user, existingPlace);
		// Retrieve all photos
		List<Photo> photos = photoRepo.getAll(placeId, owner);
		// Map photos to DTOs
		return photoMapper.toDTOs(photos);
	}

	/**
	 * Count all photos into place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CountDTO countPhotos(Integer placeId, Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Counting all photos into place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Check permission
		placeService.canGet(user, existingPlace);
		// Retrieve current photos count
		Integer currentPhotosCount = photoRepo.count(existingPlace.getId());
		// Map count to DTO
		return countMapper.toDTO(currentPhotosCount);
	}

	/**
	 * Add the photo to the place
	 *
	 * @param placeId  Integer
	 * @param photoDTO PhotoCreateDTO
	 * @param owner    Integer
	 * @return PhotoDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PhotoDTO addPhoto(Integer placeId, PhotoCreateDTO photoDTO, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Adding the photo to the place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Retrieve current photo count of the place
		Integer currentPhotoCount = photoRepo.count(placeId);
		// Check permission
		placeService.canAddPhoto(user, existingPlace, currentPhotoCount);
		// Map DTO to photo
		Photo photo = photoMapper.toEntity(photoDTO, existingPlace);
		// Add photo
		Photo addedPhoto = photoRepo.add(photo);
		// Map photo to DTO
		return photoMapper.toDTO(addedPhoto);
	}

	/**
	 * Delete the photo from the place
	 *
	 * @param placeId Integer
	 * @param photoId Integer
	 * @param owner   Integer
	 * @return PhotoDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PhotoDTO deletePhoto(Integer placeId, Integer photoId, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Deleting the photo from the place");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Check permission
		placeService.canDeletePhoto(user, existingPlace);
		// Delete photo
		Photo deletedPhoto = photoRepo.delete(photoId, placeId);
		// Map photo to DTO
		return photoMapper.toDTO(deletedPhoto);
	}
}
