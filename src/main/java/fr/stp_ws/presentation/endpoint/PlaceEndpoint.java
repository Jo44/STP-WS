package fr.stp_ws.presentation.endpoint;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.usecase.inter.IPlaceUC;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.CommentDeleteDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoDeleteDTO;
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
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.security.SecurityContextUser;
import fr.stp_ws.presentation.validation.validator.CommentValidator;
import fr.stp_ws.presentation.validation.validator.ParameterValidator;
import fr.stp_ws.presentation.validation.validator.PhotoValidator;
import fr.stp_ws.presentation.validation.validator.PlaceValidator;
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
 * Place endpoints
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Path("/place")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PlaceEndpoint extends AbstractEndpoint {

	private static final Logger LOGGER = LogManager.getLogger(PlaceEndpoint.class);
	@Context
	private SecurityContext securityContext;
	private final ParameterValidator paramValidator;
	private final PlaceValidator placeValidator;
	private final CommentValidator commentValidator;
	private final PhotoValidator photoValidator;
	private final IPlaceUC placeUC;

	/**
	 * Constructor
	 * 
	 * 
	 * @param paramValidator   ParameterValidator
	 * @param placeValidator   PlaceValidator
	 * @param commentValidator CommentValidator
	 * @param photoValidator   PhotoValidator
	 * @param placeUC          IPlaceUC
	 */
	@Inject
	public PlaceEndpoint(ParameterValidator paramValidator, PlaceValidator placeValidator,
			CommentValidator commentValidator, PhotoValidator photoValidator, IPlaceUC placeUC) {
		super();
		this.paramValidator = paramValidator;
		this.placeValidator = placeValidator;
		this.commentValidator = commentValidator;
		this.photoValidator = photoValidator;
		this.placeUC = placeUC;
	}

	/* Place - [GET] / [POST] / [PUT] / [DELETE] */

	/**
	 * Get all places (according to parameters)
	 *
	 * @param mine     Boolean
	 * @param category String
	 * @param type     String
	 * @param fromLat  Double
	 * @param toLat    Double
	 * @param fromLong Double
	 * @param toLong   Double
	 * @return List<PlaceDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint:
	// /place/list/{mine}/{category}/{type}/{fromLat}/{toLat}/{fromLong}/{toLong}
	@GET
	@Path("/list/{mine}/{category}/{type}/{fromLat}/{toLat}/{fromLong}/{toLong}")
	public List<PlaceDTO> getPlaces(@PathParam("mine") Boolean mine, @PathParam("category") String category,
			@PathParam("type") String type, @PathParam("fromLat") Double fromLat, @PathParam("toLat") Double toLat,
			@PathParam("fromLong") Double fromLong, @PathParam("toLong") Double toLong)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [GET] Places - /place/list/" + String.valueOf(mine) + "/" + category + "/"
				+ type + "/" + String.valueOf(fromLat) + "/" + String.valueOf(toLat) + "/" + String.valueOf(fromLong)
				+ "/" + String.valueOf(toLong));
		return execute(LOGGER, () -> {
			List<PlaceDTO> places = new ArrayList<>();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check entity filters
			check(paramValidator.validateEntityFilters(category, type), ErrorCode.INVALID_REQUEST,
					"Entity filters are not valid");
			// Retrieve category
			EntityCategory foundCategory = EntityCategory.fromValue(category);
			// Retrieve type
			EntityType foundType = EntityType.fromValue(type);
			// Check area search parameters
			check(paramValidator.validateAreaSearch(fromLat, toLat, fromLong, toLong), ErrorCode.INVALID_AREA_SEARCH,
					"Area search parameters are not valid");
			// Retrieve all places based on category
			switch (foundCategory) {
				// User and Tourist office
				case ALL -> {
					List<PlaceDTO> placesUser = placeUC.getAll(mine, userId, EntityCategory.USER, foundType, fromLat,
							toLat, fromLong, toLong);
					List<PlaceDTO> placesTourist = placeUC.getAll(mine, userId, EntityCategory.TOURIST, foundType,
							fromLat, toLat, fromLong, toLong);
					places.addAll(placesUser);
					places.addAll(placesTourist);
				}
				// User or Tourist office
				case USER, TOURIST ->
					places = placeUC.getAll(mine, userId, foundCategory, foundType, fromLat, toLat, fromLong, toLong);
			}
			// Return DTOs
			return places;
		});
	}

	/**
	 * Get the place
	 *
	 * @param placeId Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/{placeId}
	@GET
	@Path("/{placeId:\\d+}")
	public PlaceDTO getPlace(@PathParam("placeId") Integer placeId) throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [GET] Place - /place/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			PlaceDTO place = new PlaceDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Retrieve place
			place = placeUC.get(placeId, userId, CommentMode.MAX_3, PhotoMode.MAX_3);
			// Return DTO
			return place;
		});
	}

	/**
	 * Count owner places
	 *
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/count
	@GET
	@Path("/count")
	public CountDTO countOwnerPlaces() throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [GET] Places count - /place/count");
		return execute(LOGGER, () -> {
			CountDTO count = new CountDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Count owner places
			count = placeUC.countOwnerPlaces(userId);
			// Return DTO
			return count;
		});
	}

	/**
	 * Add the place
	 *
	 * @param placeDTO PlaceCreateDTO
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place
	@POST
	public PlaceDTO addPlace(PlaceCreateDTO placeDTO) throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [POST] Place - /place");
		return execute(LOGGER, () -> {
			PlaceDTO place = new PlaceDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place
			check(placeValidator.validateCreate(placeDTO), ErrorCode.INVALID_PLACE, "Invalid place");
			// Add place
			place = placeUC.add(placeDTO, userId);
			// Return DTO
			return place;
		});
	}

	/**
	 * Update the place
	 *
	 * @param placeDTO PlaceUpdateDTO
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place
	@PUT
	public PlaceDTO updatePlace(PlaceUpdateDTO placeDTO) throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [PUT] Place - /place");
		return execute(LOGGER, () -> {
			PlaceDTO place = new PlaceDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place
			check(placeValidator.validateUpdate(placeDTO), ErrorCode.INVALID_PLACE, "Invalid place");
			// Update place
			place = placeUC.update(placeDTO, userId);
			// Return DTO
			return place;
		});
	}

	/**
	 * Delete the place
	 *
	 * @param placeId Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/{placeId}
	@DELETE
	@Path("/{placeId:\\d+}")
	public PlaceDTO deletePlace(@PathParam("placeId") Integer placeId) throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [DELETE] Place - /place/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			PlaceDTO place = new PlaceDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Delete place
			place = placeUC.delete(placeId, userId);
			// Return DTO
			return place;
		});
	}

	/* Comment - [GET] / [POST] / [DELETE] */

	/**
	 * Get all comments
	 *
	 * @param placeId Integer
	 * @return List<CommentDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/comments/list/{placeId}
	@GET
	@Path("/comments/list/{placeId:\\d+}")
	public List<CommentDTO> getComments(@PathParam("placeId") Integer placeId)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [GET] Comments - /place/comments/list/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			List<CommentDTO> comments = new ArrayList<>();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Retrieve all comments
			comments = placeUC.getComments(placeId, userId);
			// Return DTOs
			return comments;
		});
	}

	/**
	 * Count owner comment
	 *
	 * @param placeId Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/comments/count/{placeId}
	@GET
	@Path("/comments/count/{placeId:\\d+}")
	public CountDTO countOwnerComment(@PathParam("placeId") Integer placeId)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [GET] Comments count - /place/comments/count/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			CountDTO count = new CountDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Count owner comment
			count = placeUC.countOwnerComment(placeId, userId);
			// Return DTO
			return count;
		});
	}

	/**
	 * Add the comment
	 *
	 * @param placeId    Integer
	 * @param commentDTO CommentCreateDTO
	 * @return CommentDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/comment/{placeId}
	@POST
	@Path("/comment/{placeId:\\d+}")
	public CommentDTO addComment(@PathParam("placeId") Integer placeId, CommentCreateDTO commentDTO)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [POST] Comment - /place/comment/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			CommentDTO comment = new CommentDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Check comment
			check(commentValidator.validateCreate(commentDTO), ErrorCode.INVALID_COMMENT, "Invalid comment");
			// Add comment
			comment = placeUC.addComment(placeId, commentDTO, userId);
			// Return DTO
			return comment;
		});
	}

	/**
	 * Delete the comment
	 *
	 * @param placeId    Integer
	 * @param commentDTO CommentDeleteDTO
	 * @return CommentDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/comment/{placeId}
	@DELETE
	@Path("/comment/{placeId:\\d+}")
	public CommentDTO deleteComment(@PathParam("placeId") Integer placeId, CommentDeleteDTO commentDTO)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [DELETE] Comment - /place/comment/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			CommentDTO comment = new CommentDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Check comment
			check(commentValidator.validateDelete(commentDTO), ErrorCode.INVALID_COMMENT, "Invalid comment");
			// Delete comment
			comment = placeUC.deleteComment(placeId, commentDTO.getId(), userId);
			// Return DTO
			return comment;
		});
	}

	/* Photo - [GET] / [POST] / [DELETE] */

	/**
	 * Get all photos
	 *
	 * @param placeId Integer
	 * @return List<PhotoDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/photos/list/{placeId}
	@GET
	@Path("/photos/list/{placeId:\\d+}")
	public List<PhotoDTO> getPhotos(@PathParam("placeId") Integer placeId)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [GET] Photos - /place/photos/list/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			List<PhotoDTO> photos = new ArrayList<>();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Retrieve all photos
			photos = placeUC.getPhotos(placeId, userId);
			// Return DTOs
			return photos;
		});
	}

	/**
	 * Count all photos
	 *
	 * @param placeId Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/photos/count/{placeId}
	@GET
	@Path("/photos/count/{placeId:\\d+}")
	public CountDTO countPhotos(@PathParam("placeId") Integer placeId) throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [GET] Photos count - /place/photos/count/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			CountDTO count = new CountDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Count photos
			count = placeUC.countPhotos(placeId, userId);
			// Return DTO
			return count;
		});
	}

	/**
	 * Add the photo
	 *
	 * @param placeId  Integer
	 * @param photoDTO PhotoCreateDTO
	 * @return PhotoDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/photo/{placeId}
	@POST
	@Path("/photo/{placeId:\\d+}")
	public PhotoDTO addPhoto(@PathParam("placeId") Integer placeId, PhotoCreateDTO photoDTO)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [POST] Photo - /place/photo/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			PhotoDTO photo = new PhotoDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Check photo
			check(photoValidator.validateCreate(photoDTO), ErrorCode.INVALID_PHOTO, "Invalid photo");
			// Add photo
			photo = placeUC.addPhoto(placeId, photoDTO, userId);
			// Return DTO
			return photo;
		});
	}

	/**
	 * Delete the photo
	 *
	 * @param placeId  Integer
	 * @param photoDTO PhotoDeleteDTO
	 * @return PhotoDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /place/photo/{placeId}
	@DELETE
	@Path("/photo/{placeId:\\d+}")
	public PhotoDTO deletePhoto(@PathParam("placeId") Integer placeId, PhotoDeleteDTO photoDTO)
			throws FunctionalException, TechnicalException {
		LOGGER.info("Place Endpoint --> [DELETE] Photo - /place/photo/" + String.valueOf(placeId));
		return execute(LOGGER, () -> {
			PhotoDTO photo = new PhotoDTO();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Check place ID
			check(paramValidator.validateID(placeId), ErrorCode.INVALID_PLACE_ID, "Invalid place ID");
			// Check photo
			check(photoValidator.validateDelete(photoDTO), ErrorCode.INVALID_PHOTO, "Invalid photo");
			// Delete photo
			photo = placeUC.deletePhoto(placeId, photoDTO.getId(), userId);
			// Return DTO
			return photo;
		});
	}
}
