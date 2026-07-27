package fr.stp_ws.application.config;

/**
 * Limits provider interface
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public interface ILimitsProvider {

	/* User */

	/**
	 * Get maximum places for user
	 *
	 * @return int
	 */
	public int getUserMaxPlaces();

	/**
	 * Get maximum photos per place for user
	 *
	 * @return int
	 */
	public int getUserMaxPhotosPerPlace();

	/**
	 * Get maximum placelists for user
	 *
	 * @return int
	 */
	public int getUserMaxPlacelists();

	/**
	 * Get maximum places per placelist for user
	 *
	 * @return int
	 */
	public int getUserMaxPlacesPerPlacelist();

	/* Tourist office */

	/**
	 * Get maximum places for tourist office
	 *
	 * @return int
	 */
	public int getTouristMaxPlaces();

	/**
	 * Get maximum photos per place for tourist office
	 *
	 * @return int
	 */
	public int getTouristMaxPhotosPerPlace();

	/**
	 * Get maximum placelists for tourist office
	 *
	 * @return int
	 */
	public int getTouristMaxPlacelists();

	/**
	 * Get maximum places per placelist for tourist office
	 *
	 * @return int
	 */
	public int getTouristMaxPlacesPerPlacelist();
}
