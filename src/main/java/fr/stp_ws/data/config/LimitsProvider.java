package fr.stp_ws.data.config;

import fr.stp_ws.application.config.ILimitsProvider;
import fr.stp_ws.config.Settings;
import jakarta.inject.Inject;

/**
 * Limits provider implementation
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class LimitsProvider implements ILimitsProvider {

	private final Settings settings;

	/**
	 * Constructor
	 *
	 * @param settings Settings
	 */
	@Inject
	public LimitsProvider(Settings settings) {
		super();
		this.settings = settings;
	}

	/* User */

	/**
	 * Get maximum places for user
	 *
	 * @return int
	 */
	@Override
	public int getUserMaxPlaces() {
		return settings.getInt("limit.user.max.places");
	}

	/**
	 * Get maximum photos per place for user
	 *
	 * @return int
	 */
	@Override
	public int getUserMaxPhotosPerPlace() {
		return settings.getInt("limit.user.max.photos.per.place");
	}

	/**
	 * Get maximum placelists for user
	 *
	 * @return int
	 */
	@Override
	public int getUserMaxPlacelists() {
		return settings.getInt("limit.user.max.placelists");
	}

	/**
	 * Get maximum places per placelist for user
	 *
	 * @return int
	 */
	@Override
	public int getUserMaxPlacesPerPlacelist() {
		return settings.getInt("limit.user.max.places.per.placelist");
	}

	/* Tourist office */

	/**
	 * Get maximum places for tourist office
	 *
	 * @return int
	 */
	@Override
	public int getTouristMaxPlaces() {
		return settings.getInt("limit.tourist.max.places");
	}

	/**
	 * Get maximum photos per place for tourist office
	 *
	 * @return int
	 */
	@Override
	public int getTouristMaxPhotosPerPlace() {
		return settings.getInt("limit.tourist.max.photos.per.place");
	}

	/**
	 * Get maximum placelists for tourist office
	 *
	 * @return int
	 */
	@Override
	public int getTouristMaxPlacelists() {
		return settings.getInt("limit.tourist.max.placelists");
	}

	/**
	 * Get maximum places per placelist for tourist office
	 *
	 * @return int
	 */
	@Override
	public int getTouristMaxPlacesPerPlacelist() {
		return settings.getInt("limit.tourist.max.places.per.placelist");
	}
}
