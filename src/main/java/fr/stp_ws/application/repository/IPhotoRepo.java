package fr.stp_ws.application.repository;

import java.util.List;

import fr.stp_ws.data.model.Photo;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;

/**
 * Photo repository interface
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public interface IPhotoRepo {

	/**
	 * Get all photos
	 *
	 * @param placeId Integer
	 * @param owner   Integer
	 * @return List<Photo>
	 * @throws TechnicalException
	 */
	public List<Photo> getAll(Integer placeId, Integer owner) throws TechnicalException;

	/**
	 * Get a photo
	 *
	 * @param photoId Integer
	 * @param placeId Integer
	 * @return Photo
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public Photo get(Integer photoId, Integer placeId) throws FunctionalException, TechnicalException;

	/**
	 * Add a photo
	 *
	 * @param photo Photo
	 * @return Photo
	 * @throws TechnicalException
	 */
	public Photo add(Photo photo) throws TechnicalException;

	/**
	 * Delete a photo
	 *
	 * @param photoId Integer
	 * @param placeId Integer
	 * @return Photo
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public Photo delete(Integer photoId, Integer placeId) throws FunctionalException, TechnicalException;

	/**
	 * Count the number of photos for a place
	 *
	 * @param placeId Integer
	 * @return Integer
	 * @throws TechnicalException
	 */
	public Integer count(Integer placeId) throws TechnicalException;
}
