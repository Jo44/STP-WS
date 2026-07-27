package fr.stp_ws.data.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.config.Settings;

/**
 * Limits provider tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class LimitsProviderTest {

	private Settings settings;
	private LimitsProvider limitsProvider;

	/**
	 * Set up test fixtures
	 */
	@BeforeEach
	void setUp() {
		settings = mock(Settings.class);
		limitsProvider = new LimitsProvider(settings);
	}

	/**
	 * Should return user max places
	 */
	@Test
	@DisplayName("Should return user max places")
	void shouldReturnUserMaxPlaces() {
		when(settings.getInt("limit.user.max.places")).thenReturn(20);
		assertEquals(20, limitsProvider.getUserMaxPlaces());
	}

	/**
	 * Should return user max photos per place
	 */
	@Test
	@DisplayName("Should return user max photos per place")
	void shouldReturnUserMaxPhotosPerPlace() {
		when(settings.getInt("limit.user.max.photos.per.place")).thenReturn(5);
		assertEquals(5, limitsProvider.getUserMaxPhotosPerPlace());
	}

	/**
	 * Should return user max placelists
	 */
	@Test
	@DisplayName("Should return user max placelists")
	void shouldReturnUserMaxPlacelists() {
		when(settings.getInt("limit.user.max.placelists")).thenReturn(5);
		assertEquals(5, limitsProvider.getUserMaxPlacelists());
	}

	/**
	 * Should return user max places per placelist
	 */
	@Test
	@DisplayName("Should return user max places per placelist")
	void shouldReturnUserMaxPlacesPerPlacelist() {
		when(settings.getInt("limit.user.max.places.per.placelist")).thenReturn(10);
		assertEquals(10, limitsProvider.getUserMaxPlacesPerPlacelist());
	}

	/**
	 * Should return tourist max places
	 */
	@Test
	@DisplayName("Should return tourist max places")
	void shouldReturnTouristMaxPlaces() {
		when(settings.getInt("limit.tourist.max.places")).thenReturn(500);
		assertEquals(500, limitsProvider.getTouristMaxPlaces());
	}

	/**
	 * Should return tourist max photos per place
	 */
	@Test
	@DisplayName("Should return tourist max photos per place")
	void shouldReturnTouristMaxPhotosPerPlace() {
		when(settings.getInt("limit.tourist.max.photos.per.place")).thenReturn(20);
		assertEquals(20, limitsProvider.getTouristMaxPhotosPerPlace());
	}

	/**
	 * Should return tourist max placelists
	 */
	@Test
	@DisplayName("Should return tourist max placelists")
	void shouldReturnTouristMaxPlacelists() {
		when(settings.getInt("limit.tourist.max.placelists")).thenReturn(20);
		assertEquals(20, limitsProvider.getTouristMaxPlacelists());
	}

	/**
	 * Should return tourist max places per placelist
	 */
	@Test
	@DisplayName("Should return tourist max places per placelist")
	void shouldReturnTouristMaxPlacesPerPlacelist() {
		when(settings.getInt("limit.tourist.max.places.per.placelist")).thenReturn(100);
		assertEquals(100, limitsProvider.getTouristMaxPlacesPerPlacelist());
	}
}
