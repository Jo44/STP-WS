package fr.stp_ws.presentation.endpoint;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.usecase.inter.IPlacelistUC;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.CommentDeleteDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.CountDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlacelistDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.security.SecurityContextUser;
import fr.stp_ws.presentation.validation.validator.CommentValidator;
import fr.stp_ws.presentation.validation.validator.ParameterValidator;
import fr.stp_ws.presentation.validation.validator.PlacelistValidator;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

/**
 * Placelist endpoints
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Path("/placelist")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PlacelistEndpoint extends AbstractEndpoint {

	private static final Logger LOGGER = LogManager.getLogger(PlacelistEndpoint.class);
	@Context
	private SecurityContext securityContext;
	private final ParameterValidator paramValidator;
	private final PlacelistValidator placelistValidator;
	private final CommentValidator commentValidator;
	private final IPlacelistUC placelistUC;

	/**
	 * Constructor
	 * 
	 * @param paramValidator     ParameterValidator
	 * @param placelistValidator PlacelistValidator
	 * @param commentValidator   CommentValidator
	 * @param placelistUC        IPlacelistUC
	 */
	@Inject
	public PlacelistEndpoint(ParameterValidator paramValidator, PlacelistValidator placelistValidator,
			CommentValidator commentValidator, IPlacelistUC placelistUC) {
		super();
		this.paramValidator = paramValidator;
		this.placelistValidator = placelistValidator;
		this.commentValidator = commentValidator;
		this.placelistUC = placelistUC;
	}

	/* Placelist - [GET] / [POST] / [PUT] / [DELETE] */

	/**
	 * Get all placelists (according to parameters)
	 *
	 * @param mine     Boolean
	 * @param category String
	 * @param type     String
	 * @return List<PlacelistDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/list/{mine}/{category}/{type}
	@GET
	@Path("/list/{mine}/{category}/{type}")
	public List<PlacelistDTO> getPlacelists(@PathParam("mine") Boolean mine, @PathParam("category") String category,
			@PathParam("type") String type) throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [GET] Placelists - /placelist/list/" + String.valueOf(mine) + "/" + category
				+ "/" + type);
		return execute(LOGGER, () -> {
			List<PlacelistDTO> placelists = new ArrayList<>();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check entity filters
			check(paramValidator.validateEntityFilters(category, type), ErrorCode.INVALID_REQUEST,
					"Entity filters are not valid");
			// Retrieve category
			EntityCategory foundCategory = EntityCategory.fromValue(category);
			// Retrieve type
			EntityType foundType = EntityType.fromValue(type);
			// Retrieve all placelists based on category
			switch (foundCategory) {
				// User and Tourist office
				case ALL -> {
					List<PlacelistDTO> placelistsUser = placelistUC.getAll(mine, userId, EntityCategory.USER,
							foundType);
					List<PlacelistDTO> placelistsTourist = placelistUC.getAll(mine, userId, EntityCategory.TOURIST,
							foundType);
					placelists.addAll(placelistsUser);
					placelists.addAll(placelistsTourist);
				}
				// User or Tourist office
				case USER, TOURIST -> placelists = placelistUC.getAll(mine, userId, foundCategory, foundType);
			}
			// Return DTOs
			return placelists;
		});
	}

	/**
	 * Get the placelist
	 *
	 * @param placelistId Integer
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/{placelistId}
	@GET
	@Path("/{placelistId:\\d+}")
	public PlacelistDTO getPlacelist(@PathParam("placelistId") Integer placelistId)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [GET] Placelist - /placelist/" + String.valueOf(placelistId));
		return execute(LOGGER, () -> {
			PlacelistDTO placelist = new PlacelistDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist ID
			check(paramValidator.validateID(placelistId), ErrorCode.INVALID_PLACELIST_ID, "Invalid placelist ID");
			// Retrieve placelist
			placelist = placelistUC.get(placelistId, userId, PlacelistMode.WITH_PLACES, CommentMode.MAX_3);
			// Return DTO
			return placelist;
		});
	}

	/**
	 * Count owner placelists
	 *
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/count
	@GET
	@Path("/count")
	public CountDTO countOwnerPlacelists() throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [GET] Placelists count - /placelist/count");
		return execute(LOGGER, () -> {
			CountDTO count = new CountDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Count owner placelists
			count = placelistUC.countOwnerPlacelists(userId);
			// Return DTO
			return count;
		});
	}

	/**
	 * Add the placelist
	 *
	 * @param placelistDTO PlacelistCreateDTO
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist
	@POST
	public PlacelistDTO addPlacelist(PlacelistCreateDTO placelistDTO) throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [POST] Placelist - /placelist/");
		return execute(LOGGER, () -> {
			PlacelistDTO placelist = new PlacelistDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist
			check(placelistValidator.validateCreate(placelistDTO), ErrorCode.INVALID_PLACELIST, "Invalid placelist");
			// Add placelist
			placelist = placelistUC.add(placelistDTO, userId);
			// Return DTO
			return placelist;
		});
	}

	/**
	 * Update the placelist
	 *
	 * @param placelistDTO PlacelistUpdateDTO
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist
	@PUT
	public PlacelistDTO updatePlacelist(PlacelistUpdateDTO placelistDTO)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [PUT] Placelist - /placelist");
		return execute(LOGGER, () -> {
			PlacelistDTO placelist = new PlacelistDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist
			check(placelistValidator.validateUpdate(placelistDTO), ErrorCode.INVALID_PLACELIST, "Invalid placelist");
			// Update placelist
			placelist = placelistUC.update(placelistDTO, userId);
			// Return DTO
			return placelist;
		});
	}

	/**
	 * Delete the placelist
	 *
	 * @param placelistId Integer
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/{placelistId}
	@DELETE
	@Path("/{placelistId:\\d+}")
	public PlacelistDTO deletePlacelist(@PathParam("placelistId") Integer placelistId)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [DELETE] Placelist - /placelist/" + String.valueOf(placelistId));
		return execute(LOGGER, () -> {
			PlacelistDTO placelist = new PlacelistDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist ID
			check(paramValidator.validateID(placelistId), ErrorCode.INVALID_PLACELIST_ID, "Invalid placelist ID");
			// Delete placelist
			placelist = placelistUC.delete(placelistId, userId);
			// Return DTO
			return placelist;
		});
	}

	/* Comment - [GET] / [POST] / [DELETE] */

	/**
	 * Get all comments
	 *
	 * @param placelistId Integer
	 * @return List<CommentDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/comments/list/{placelistId}
	@GET
	@Path("/comments/list/{placelistId:\\d+}")
	public List<CommentDTO> getComments(@PathParam("placelistId") Integer placelistId)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [GET] Comments - /placelist/comments/list/" + String.valueOf(placelistId));
		return execute(LOGGER, () -> {
			List<CommentDTO> comments = new ArrayList<>();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist ID
			check(paramValidator.validateID(placelistId), ErrorCode.INVALID_PLACELIST_ID, "Invalid placelist ID");
			// Retrieve all comments
			comments = placelistUC.getComments(placelistId, userId);
			// Return DTOs
			return comments;
		});
	}

	/**
	 * Count owner comment
	 *
	 * @param placelistId Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/comments/count/{placelistId}
	@GET
	@Path("/comments/count/{placelistId:\\d+}")
	public CountDTO countOwnerComment(@PathParam("placelistId") Integer placelistId)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [GET] Comments count - /placelist/comments/count/"
				+ String.valueOf(placelistId));
		return execute(LOGGER, () -> {
			CountDTO count = new CountDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist ID
			check(paramValidator.validateID(placelistId), ErrorCode.INVALID_PLACELIST_ID, "Invalid placelist ID");
			// Count owner comment
			count = placelistUC.countOwnerComment(placelistId, userId);
			// Return DTO
			return count;
		});
	}

	/**
	 * Add the comment
	 *
	 * @param placelistId Integer
	 * @param commentDTO  CommentCreateDTO
	 * @return CommentDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/comment/{placelistId}
	@POST
	@Path("/comment/{placelistId:\\d+}")
	public CommentDTO addComment(@PathParam("placelistId") Integer placelistId, CommentCreateDTO commentDTO)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [POST] Comment - /placelist/comment/" + String.valueOf(placelistId));
		return execute(LOGGER, () -> {
			CommentDTO comment = new CommentDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist ID
			check(paramValidator.validateID(placelistId), ErrorCode.INVALID_PLACELIST_ID, "Invalid placelist ID");
			// Check comment
			check(commentValidator.validateCreate(commentDTO), ErrorCode.INVALID_COMMENT, "Invalid comment");
			// Add comment
			comment = placelistUC.addComment(placelistId, commentDTO, userId);
			// Return DTO
			return comment;
		});
	}

	/**
	 * Delete the comment
	 *
	 * @param placelistId Integer
	 * @param commentDTO  CommentDeleteDTO
	 * @return CommentDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/comment/{placelistId}
	@DELETE
	@Path("/comment/{placelistId:\\d+}")
	public CommentDTO deleteComment(@PathParam("placelistId") Integer placelistId, CommentDeleteDTO commentDTO)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [DELETE] Comment - /placelist/comment/" + String.valueOf(placelistId));
		return execute(LOGGER, () -> {
			CommentDTO comment = new CommentDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist ID
			check(paramValidator.validateID(placelistId), ErrorCode.INVALID_PLACELIST_ID, "Invalid placelist ID");
			// Check comment
			check(commentValidator.validateDelete(commentDTO), ErrorCode.INVALID_COMMENT, "Invalid comment");
			// Delete comment
			comment = placelistUC.deleteComment(placelistId, commentDTO.getId(), userId);
			// Return DTO
			return comment;
		});
	}

	/* Place - [GET] / [POST] / [DELETE] */

	/**
	 * Count all places in the placelist
	 *
	 * @param placelistId Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/places/count/{placelistId}
	@GET
	@Path("/places/count/{placelistId:\\d+}")
	public CountDTO countPlacesInPlacelist(@PathParam("placelistId") Integer placelistId)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [GET] Places in placelist count - /placelist/places/count/"
				+ String.valueOf(placelistId));
		return execute(LOGGER, () -> {
			CountDTO count = new CountDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist ID
			check(paramValidator.validateID(placelistId), ErrorCode.INVALID_PLACELIST_ID, "Invalid placelist ID");
			// Count places in placelist
			count = placelistUC.countPlacesInPlacelist(placelistId, userId);
			// Return DTO
			return count;
		});
	}

	/**
	 * Add the place
	 *
	 * @param placelistId Integer
	 * @param placeId     Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/{placelistId}/place/{placeId}
	@POST
	@Path("/{placelistId:\\d+}/place/{placeId:\\d+}")
	public PlaceDTO addPlaceToPlacelist(@PathParam("placelistId") Integer placelistId,
			@PathParam("placeId") Integer placeId) throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [POST] Place in placelist - /placelist/" + String.valueOf(placelistId)
				+ "/place/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			PlaceDTO place = new PlaceDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist ID
			check(paramValidator.validateID(placelistId), ErrorCode.INVALID_PLACELIST_ID, "Invalid placelist ID");
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Add place
			place = placelistUC.addPlace(placelistId, placeId, userId);
			// Return DTO
			return place;
		});
	}

	/**
	 * Remove the place
	 *
	 * @param placelistId Integer
	 * @param placeId     Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /placelist/{placelistId}/place/{placeId}
	@DELETE
	@Path("/{placelistId:\\d+}/place/{placeId:\\d+}")
	public PlaceDTO removePlaceFromPlacelist(@PathParam("placelistId") Integer placelistId,
			@PathParam("placeId") Integer placeId) throws FunctionalException, TechnicalException {
		LOGGER.info("Placelist Endpoint --> [DELETE] Place in placelist - /placelist/" + String.valueOf(placelistId)
				+ "/place/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			PlaceDTO place = new PlaceDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check placelist ID
			check(paramValidator.validateID(placelistId), ErrorCode.INVALID_PLACELIST_ID, "Invalid placelist ID");
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Remove place
			place = placelistUC.removePlace(placelistId, placeId, userId);
			// Return DTO
			return place;
		});
	}
}
