package fr.stp_ws.application.usecase.inter;

import java.util.List;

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

/**
 * Place use-cases interface
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public interface IPlaceUC {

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
	public List<PlaceDTO> getAll(Boolean mine, Integer owner, EntityCategory category, EntityType type, Double fromLat,
			Double toLat, Double fromLong, Double toLong) throws TechnicalException;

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
	public PlaceDTO get(Integer placeId, Integer owner, CommentMode commentMode, PhotoMode photoMode)
			throws FunctionalException, TechnicalException;

	/**
	 * Count owner places
	 *
	 * @param owner Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public CountDTO countOwnerPlaces(Integer owner) throws FunctionalException, TechnicalException;

	/**
	 * Add the place
	 *
	 * @param placeDTO PlaceCreateDTO
	 * @param owner    Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public PlaceDTO add(PlaceCreateDTO placeDTO, Integer owner) throws FunctionalException, TechnicalException;

	/**
	 * Update the place
	 *
	 * @param placeDTO PlaceUpdateDTO
	 * @param owner    Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public PlaceDTO update(PlaceUpdateDTO placeDTO, Integer owner) throws FunctionalException, TechnicalException;

	/**
	 * Delete the place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return PlaceDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public PlaceDTO delete(Integer placeId, Integer owner) throws FunctionalException, TechnicalException;

	/**
	 * Get all comments into place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return List<CommentDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public List<CommentDTO> getComments(Integer placeId, Integer owner) throws FunctionalException, TechnicalException;

	/**
	 * Count owner comment into place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public CountDTO countOwnerComment(Integer placeId, Integer owner) throws FunctionalException, TechnicalException;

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
	public CommentDTO addComment(Integer placeId, CommentCreateDTO commentDTO, Integer owner)
			throws FunctionalException, TechnicalException;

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
	public CommentDTO deleteComment(Integer placeId, Integer commentId, Integer owner)
			throws FunctionalException, TechnicalException;

	/**
	 * Get all photos into place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return List<PhotoDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public List<PhotoDTO> getPhotos(Integer placeId, Integer owner) throws FunctionalException, TechnicalException;

	/**
	 * Count all photos into place
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public CountDTO countPhotos(Integer placeId, Integer owner) throws FunctionalException, TechnicalException;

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
	public PhotoDTO addPhoto(Integer placeId, PhotoCreateDTO photoDTO, Integer owner)
			throws FunctionalException, TechnicalException;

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
	public PhotoDTO deletePhoto(Integer placeId, Integer photoId, Integer owner)
			throws FunctionalException, TechnicalException;
}
