package fr.stp_ws.application.repository;

import java.util.List;

import fr.stp_ws.data.model.Place;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;

/**
 * Place repository interface
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public interface IPlaceRepo {

	/**
	 * Get all places
	 *
	 * @param mine     Boolean
	 * @param owner    Integer
	 * @param category EntityCategory
	 * @param type     EntityType
	 * @param fromLat  Double
	 * @param toLat    Double
	 * @param fromLong Double
	 * @param toLong   Double
	 * @return List<Place>
	 * @throws TechnicalException
	 */
	public List<Place> getAll(Boolean mine, Integer owner, EntityCategory category, EntityType type, Double fromLat,
			Double toLat, Double fromLong, Double toLong) throws TechnicalException;

	/**
	 * Get a place
	 *
	 * @param placeId     Integer
	 * @param commentMode CommentMode
	 * @param photoMode   PhotoMode
	 * @return Place
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public Place get(Integer placeId, CommentMode commentMode, PhotoMode photoMode)
			throws FunctionalException, TechnicalException;

	/**
	 * Add a place
	 *
	 * @param place Place
	 * @return Place
	 * @throws TechnicalException
	 */
	public Place add(Place place) throws TechnicalException;

	/**
	 * Update a place
	 *
	 * @param place Place
	 * @return Place
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public Place update(Place place) throws FunctionalException, TechnicalException;

	/**
	 * Delete a place
	 *
	 * @param placeId Integer
	 * @return Place
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public Place delete(Integer placeId) throws FunctionalException, TechnicalException;

	/**
	 * Count the number of places for a user
	 *
	 * @param userId Integer
	 * @return Integer
	 * @throws TechnicalException
	 */
	public Integer count(Integer userId) throws TechnicalException;
}
