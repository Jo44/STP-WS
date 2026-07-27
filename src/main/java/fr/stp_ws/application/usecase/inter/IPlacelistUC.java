package fr.stp_ws.application.usecase.inter;

import java.util.List;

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
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;

/**
 * Placelist use-cases interface
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public interface IPlacelistUC {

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
	public List<PlacelistDTO> getAll(Boolean mine, Integer owner, EntityCategory category, EntityType type)
			throws TechnicalException;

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
	public PlacelistDTO get(Integer placelistId, Integer owner, PlacelistMode placelistMode, CommentMode commentMode)
			throws FunctionalException, TechnicalException;

	/**
	 * Count owner placelists
	 *
	 * @param owner Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public CountDTO countOwnerPlacelists(Integer owner) throws FunctionalException, TechnicalException;

	/**
	 * Add the placelist
	 *
	 * @param placelistDTO PlacelistCreateDTO
	 * @param owner        Integer
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public PlacelistDTO add(PlacelistCreateDTO placelistDTO, Integer owner)
			throws FunctionalException, TechnicalException;

	/**
	 * Update the placelist
	 *
	 * @param placelistDTO PlacelistUpdateDTO
	 * @param owner        Integer
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public PlacelistDTO update(PlacelistUpdateDTO placelistDTO, Integer owner)
			throws FunctionalException, TechnicalException;

	/**
	 * Delete the placelist
	 *
	 * @param placelistId Integer
	 * @param owner       Integer
	 * @return PlacelistDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public PlacelistDTO delete(Integer placelistId, Integer owner) throws FunctionalException, TechnicalException;

	/**
	 * Get all comments into placelist
	 *
	 * @param placelistId Integer
	 * @param owner       Integer
	 * @return List<CommentDTO>
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public List<CommentDTO> getComments(Integer placelistId, Integer owner)
			throws FunctionalException, TechnicalException;

	/**
	 * Count owner comment into placelist
	 *
	 * @param placelistId Integer
	 * @param owner       Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public CountDTO countOwnerComment(Integer placelistId, Integer owner)
			throws FunctionalException, TechnicalException;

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
	public CommentDTO addComment(Integer placelistId, CommentCreateDTO commentDTO, Integer owner)
			throws FunctionalException, TechnicalException;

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
	public CommentDTO deleteComment(Integer placelistId, Integer commentId, Integer owner)
			throws FunctionalException, TechnicalException;

	/**
	 * Count all places in the placelist
	 *
	 * @param placelistId Integer
	 * @param owner       Integer
	 * @return CountDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public CountDTO countPlacesInPlacelist(Integer placelistId, Integer owner)
			throws FunctionalException, TechnicalException;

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
	public PlaceDTO addPlace(Integer placelistId, Integer placeId, Integer owner)
			throws FunctionalException, TechnicalException;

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
	public PlaceDTO removePlace(Integer placelistId, Integer placeId, Integer owner)
			throws FunctionalException, TechnicalException;
}
