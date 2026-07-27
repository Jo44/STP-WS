package fr.stp_ws.application.usecase.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.mapper.CommentMapper;
import fr.stp_ws.application.mapper.CountMapper;
import fr.stp_ws.application.mapper.PlaceMapper;
import fr.stp_ws.application.mapper.PlacelistMapper;
import fr.stp_ws.application.repository.ICommentRepo;
import fr.stp_ws.application.repository.IPlaceRepo;
import fr.stp_ws.application.repository.IPlacelistRepo;
import fr.stp_ws.application.repository.IUserRepo;
import fr.stp_ws.application.service.PlacelistService;
import fr.stp_ws.application.usecase.inter.IPlacelistUC;
import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.CountDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlacelistDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;
import jakarta.inject.Inject;

/**
 * Placelist use-cases implementation
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PlacelistUC implements IPlacelistUC {

	private static final Logger LOGGER = LogManager.getLogger(PlacelistUC.class);
	private final IUserRepo userRepo;
	private final IPlaceRepo placeRepo;
	private final IPlacelistRepo placelistRepo;
	private final ICommentRepo commentRepo;
	private final PlacelistService placelistService;
	private final PlaceMapper placeMapper;
	private final PlacelistMapper placelistMapper;
	private final CommentMapper commentMapper;
	private final CountMapper countMapper;

	/**
	 * Constructor
	 *
	 * @param userRepo         IUserRepo
	 * @param placeRepo        IPlaceRepo
	 * @param placelistRepo    IPlacelistRepo
	 * @param commentRepo      ICommentRepo
	 * @param placelistService PlacelistService
	 * @param placeMapper      PlaceMapper
	 * @param placelistMapper  PlacelistMapper
	 * @param commentMapper    CommentMapper
	 * @param countMapper      CountMapper
	 */
	@Inject
	public PlacelistUC(IUserRepo userRepo, IPlaceRepo placeRepo, IPlacelistRepo placelistRepo, ICommentRepo commentRepo,
			PlacelistService placelistService, PlaceMapper placeMapper, PlacelistMapper placelistMapper,
			CommentMapper commentMapper, CountMapper countMapper) {
		super();
		this.userRepo = userRepo;
		this.placeRepo = placeRepo;
		this.placelistRepo = placelistRepo;
		this.commentRepo = commentRepo;
		this.placelistService = placelistService;
		this.placeMapper = placeMapper;
		this.placelistMapper = placelistMapper;
		this.commentMapper = commentMapper;
		this.countMapper = countMapper;
	}

	/* Placelist - Get / Count */

	/**
	 * Get all placelists (according to the parameters)
	 *
	 * @param mine     Boolean
	 * @param owner    Integer
	 * @param category EntityCategory
	 * @param type     EntityType
	 * @return List<PlacelistDTO>
	 * @throws TechnicalException
	 */
	@Override
	public List<PlacelistDTO> getAll(Boolean mine, Integer owner, EntityCategory category, EntityType type)
			throws TechnicalException {
		LOGGER.debug("Retrieving all placelists");
		List<Placelist> placelists = null;
		// Based on the category
		switch (category) {
			// Retrieve all placelists (User and Tourist)
			case ALL -> {
				List<Placelist> placelistsUser = placelistRepo.getAll(mine, owner, EntityCategory.USER, type);
				List<Placelist> placelistsTourist = placelistRepo.getAll(mine, owner, EntityCategory.TOURIST, type);
				placelistsUser.addAll(placelistsTourist);
				placelists = placelistsUser;
			}
			// Retrieve all placelists (User)
			case USER -> {
				placelists = placelistRepo.getAll(mine, owner, EntityCategory.USER, type);
			}
			// Retrieve all placelists (Tourist)
			case TOURIST -> {
				placelists = placelistRepo.getAll(mine, owner, EntityCategory.TOURIST, type);
			}
		}
		// Map placelists to DTOs
		return placelistMapper.toBasicDTOs(placelists);
	}

	/**
	 * Get the placelist (according to the parameters)
	 *
	 * @param placelistId   Integer
	 * @param owner         Integer
	 * @param placelistMode PlacelistMode
	 * @param commentMode   CommentMode
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlacelistDTO get(Integer placelistId, Integer owner, PlacelistMode placelistMode, CommentMode commentMode)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Retrieving the placelist");
		// Retrieve placelist
		Placelist placelist = placelistRepo.get(placelistId, placelistMode, commentMode);
		// Retrieve user
		User user = userRepo.getById(owner);
		// Check permission
		placelistService.canGet(user, placelist);
		// Map placelist to DTO
		return placelistMapper.toFullDTO(placelist, placelistMode, commentMode);
	}

	/**
	 * Count owner placelists
	 *
	 * @param owner Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CountDTO countOwnerPlacelists(Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Counting owner placelists");
		// Retrieve current placelists count
		Integer currentPlacelistsCount = placelistRepo.count(owner);
		// Map count to DTO
		return countMapper.toDTO(currentPlacelistsCount);
	}

	/* Placelist - Add / Update / Delete */

	/**
	 * Add the placelist
	 *
	 * @param placelistDTO PlacelistCreateDTO
	 * @param owner        Integer
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlacelistDTO add(PlacelistCreateDTO placelistDTO, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Adding the placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Map DTO to placelist
		Placelist placelist = placelistMapper.toEntity(placelistDTO, user);
		// Retrieve current placelist count of the user
		Integer currentPlacelistCount = placelistRepo.count(owner);
		// Check permission
		placelistService.canAdd(user, placelist, currentPlacelistCount);
		// Add placelist
		Placelist addedPlacelist = placelistRepo.add(placelist);
		// Map placelist to DTO
		return placelistMapper.toBasicDTO(addedPlacelist);
	}

	/**
	 * Update the placelist
	 *
	 * @param placelistDTO PlacelistUpdateDTO
	 * @param owner        Integer
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlacelistDTO update(PlacelistUpdateDTO placelistDTO, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Updating the placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve existing placelist
		Placelist existingPlacelist = placelistRepo.get(placelistDTO.getId(), PlacelistMode.WITHOUT_PLACES,
				CommentMode.NONE);
		// Check permission
		placelistService.canUpdate(user, existingPlacelist);
		// Modify placelist
		placelistMapper.applyUpdate(placelistDTO, existingPlacelist);
		// Update placelist
		Placelist updatedPlacelist = placelistRepo.update(existingPlacelist);
		// Map placelist to DTO
		return placelistMapper.toBasicDTO(updatedPlacelist);
	}

	/**
	 * Delete the placelist
	 *
	 * @param placelistId Integer
	 * @param owner       Integer
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlacelistDTO delete(Integer placelistId, Integer owner) throws FunctionalException, TechnicalException {
		LOGGER.debug("Deleting the placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve placelist
		Placelist existingPlacelist = placelistRepo.get(placelistId, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE);
		// Check permission
		placelistService.canDelete(user, existingPlacelist);
		// Delete placelist
		Placelist deletedPlacelist = placelistRepo.delete(existingPlacelist.getId());
		// Map placelist to DTO
		return placelistMapper.toBasicDTO(deletedPlacelist);
	}

	/* Comment - Get / Count / Add / Delete */

	/**
	 * Get all comments into placelist
	 *
	 * @param placelistId Integer
	 * @param owner       Integer
	 * @return List<CommentDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public List<CommentDTO> getComments(Integer placelistId, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Retrieving all comments into placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve placelist
		Placelist existingPlacelist = placelistRepo.get(placelistId, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE);
		// Check permission
		placelistService.canGet(user, existingPlacelist);
		// Retrieve all comments
		List<Comment> comments = commentRepo.getAll(placelistId, owner, Placelist.class);
		// Map comments to DTOs
		return commentMapper.toDTOs(comments);
	}

	/**
	 * Count owner comment into placelist
	 *
	 * @param placelistId Integer
	 * @param owner       Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CountDTO countOwnerComment(Integer placelistId, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Counting owner comment into placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve placelist
		Placelist existingPlacelist = placelistRepo.get(placelistId, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE);
		// Check permission
		placelistService.canGet(user, existingPlacelist);
		// Check if the owner has already commented
		Boolean hasCommented = commentRepo.hasCommented(placelistId, owner, Placelist.class);
		// Retrieve current owner comment count
		Integer currentCommentCount = Boolean.TRUE.equals(hasCommented) ? 1 : 0;
		// Map count to DTO
		return countMapper.toDTO(currentCommentCount);
	}

	/**
	 * Add the comment to the placelist
	 *
	 * @param placelistId Integer
	 * @param commentDTO  CommentCreateDTO
	 * @param owner       Integer
	 * @return CommentDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CommentDTO addComment(Integer placelistId, CommentCreateDTO commentDTO, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Adding the comment to the placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve placelist
		Placelist existingPlacelist = placelistRepo.get(placelistId, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE);
		// Check if the user has already commented the placelist
		Boolean hasCommentedPlacelist = commentRepo.hasCommented(placelistId, owner, Placelist.class);
		// Check permission
		placelistService.canAddComment(user, existingPlacelist, hasCommentedPlacelist);
		// Map DTO to comment
		CommentPlacelist comment = (CommentPlacelist) commentMapper.toEntity(commentDTO, user, existingPlacelist,
				Placelist.class);
		// Add comment
		Comment addedComment = commentRepo.add(placelistId, comment, Placelist.class);
		// Map comment to DTO
		return commentMapper.toDTO(addedComment);
	}

	/**
	 * Delete the comment from the placelist
	 *
	 * @param placelistId Integer
	 * @param commentId   Integer
	 * @param owner       Integer
	 * @return CommentDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CommentDTO deleteComment(Integer placelistId, Integer commentId, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Deleting the comment from the placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve placelist
		Placelist existingPlacelist = placelistRepo.get(placelistId, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE);
		// Retrieve comment
		Comment existingComment = commentRepo.get(commentId, placelistId, Placelist.class);
		// Check permission
		placelistService.canDeleteComment(user, existingPlacelist, existingComment);
		// Delete comment
		CommentPlacelist deletedComment = (CommentPlacelist) commentRepo.delete(existingComment.getId(), placelistId,
				Placelist.class);
		// Map comment to DTO
		return commentMapper.toDTO(deletedComment);
	}

	/* Place - Count / Add / Remove */

	/**
	 * Count all places in the placelist
	 *
	 * @param placelistId Integer
	 * @param owner       Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public CountDTO countPlacesInPlacelist(Integer placelistId, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Counting places in the placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve placelist
		Placelist existingPlacelist = placelistRepo.get(placelistId, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE);
		// Check permission
		placelistService.canGet(user, existingPlacelist);
		// Retrieve current places in placelist count
		Integer currentPlacesInPlacelistCount = placelistRepo.countPlacesIn(placelistId);
		// Map count to DTO
		return countMapper.toDTO(currentPlacesInPlacelistCount);
	}

	/**
	 * Add the place to the placelist
	 *
	 * @param placelistId Integer
	 * @param placeId     Integer
	 * @param owner       Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlaceDTO addPlace(Integer placelistId, Integer placeId, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Adding the place to the placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve placelist
		Placelist existingPlacelist = placelistRepo.get(placelistId, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE);
		// Retrieve place
		Place existingPlace = placeRepo.get(placeId, CommentMode.NONE, PhotoMode.NONE);
		// Retrieve current number of places already in the placelist
		Integer currentPlaceCount = placelistRepo.countPlacesIn(placelistId);
		// Check permission
		placelistService.canAddPlace(user, existingPlacelist, existingPlace, currentPlaceCount);
		// Add place
		Place addedPlace = placelistRepo.addPlace(placelistId, placeId);
		// Map place to DTO
		return placeMapper.toBasicDTO(addedPlace);
	}

	/**
	 * Remove the place from the placelist
	 *
	 * @param placelistId Integer
	 * @param placeId     Integer
	 * @param owner       Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public PlaceDTO removePlace(Integer placelistId, Integer placeId, Integer owner)
			throws FunctionalException, TechnicalException {
		LOGGER.debug("Removing the place from the placelist");
		// Retrieve user
		User user = userRepo.getById(owner);
		// Retrieve placelist
		Placelist existingPlacelist = placelistRepo.get(placelistId, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE);
		// Check permission
		placelistService.canRemovePlace(user, existingPlacelist);
		// Remove place
		Place removedPlace = placelistRepo.removePlace(placelistId, placeId);
		// Map place to DTO
		return placeMapper.toBasicDTO(removedPlace);
	}
}
