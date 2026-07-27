package fr.stp_ws.application.mapper;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.service.PlaceEnrichmentService;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.PlaceTourist;
import fr.stp_ws.data.model.PlaceUser;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.resource.request.PlaceCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import jakarta.inject.Inject;

/**
 * Place mapper
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PlaceMapper {

	private static final Logger LOGGER = LogManager.getLogger(PlaceMapper.class);
	private final PlaceEnrichmentService enrichmentService;

	/**
	 * Constructor
	 * 
	 * @param enrichmentService PlaceEnrichmentService
	 */
	@Inject
	public PlaceMapper(PlaceEnrichmentService enrichmentService) {
		this.enrichmentService = enrichmentService;
	}

	/**
	 * Map place to full DTO
	 *
	 * @param place       Place
	 * @param commentMode CommentMode
	 * @param photoMode   PhotoMode
	 * @return PlaceDTO
	 */
	public PlaceDTO toFullDTO(Place place, CommentMode commentMode, PhotoMode photoMode) {
		if (place == null) {
			return null;
		}
		LOGGER.debug("Mapping place to full DTO");
		PlaceDTO placeDTO = new PlaceDTO();
		placeDTO.setId(place.getId());
		placeDTO.setLatitude(place.getLatitude());
		placeDTO.setLongitude(place.getLongitude());
		placeDTO.setVisibility(place.getVisibility());
		placeDTO.setType(place.getType());
		placeDTO.setTotalComments(place.getTotalComments());
		placeDTO.setRating(place.getRating());
		placeDTO.setTotalPhotos(place.getTotalPhotos());
		placeDTO.setTitle(place.getTitle());
		placeDTO.setDescription(place.getDescription());
		placeDTO.setOpeningHours(place.getOpeningHours());
		placeDTO.setCreationDate(place.getCreationDate());
		placeDTO.setLastUpdate(place.getLastUpdate());
		// Get owner and category (with fallback)
		try {
			placeDTO.setOwner(place.getOwner().getName());
			placeDTO.setCategory(place.getOwner().getTourist() ? EntityCategory.TOURIST : EntityCategory.USER);
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving owner for place");
			placeDTO.setOwner("Unknown user");
			placeDTO.setCategory(EntityCategory.USER);
		}
		// Enrich with comments
		enrichmentService.enrichWithComments(place, placeDTO, commentMode);
		// Enrich with photos
		enrichmentService.enrichWithPhotos(place, placeDTO, photoMode);
		return placeDTO;
	}

	/**
	 * Map place to basic DTO
	 *
	 * @param place Place
	 * @return PlaceDTO
	 */
	public PlaceDTO toBasicDTO(Place place) {
		if (place == null) {
			return null;
		}
		LOGGER.debug("Mapping place to basic DTO");
		PlaceDTO placeDTO = new PlaceDTO();
		placeDTO.setId(place.getId());
		placeDTO.setLatitude(place.getLatitude());
		placeDTO.setLongitude(place.getLongitude());
		placeDTO.setVisibility(place.getVisibility());
		placeDTO.setType(place.getType());
		placeDTO.setTotalComments(place.getTotalComments());
		placeDTO.setRating(place.getRating());
		placeDTO.setTotalPhotos(place.getTotalPhotos());
		placeDTO.setTitle(place.getTitle());
		placeDTO.setDescription(place.getDescription());
		placeDTO.setOpeningHours(place.getOpeningHours());
		placeDTO.setCreationDate(place.getCreationDate());
		placeDTO.setLastUpdate(place.getLastUpdate());
		// Get owner and category (with fallback)
		try {
			placeDTO.setOwner(place.getOwner().getName());
			placeDTO.setCategory(place.getOwner().getTourist() ? EntityCategory.TOURIST : EntityCategory.USER);
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving owner for place");
			placeDTO.setOwner("Unknown user");
			placeDTO.setCategory(EntityCategory.USER);
		}
		placeDTO.setComments(new ArrayList<>());
		placeDTO.setPhotos(new ArrayList<>());
		return placeDTO;
	}

	/**
	 * Map places to full DTOs
	 *
	 * @param places      List<Place>
	 * @param commentMode CommentMode
	 * @param photoMode   PhotoMode
	 * @return List<PlaceDTO>
	 */
	public List<PlaceDTO> toFullDTOs(List<Place> places, CommentMode commentMode, PhotoMode photoMode) {
		if (places == null) {
			return new ArrayList<>();
		}
		LOGGER.debug("Mapping places to full DTOs");
		return places.stream().map(place -> toFullDTO(place, commentMode, photoMode)).collect(Collectors.toList());
	}

	/**
	 * Map places to basic DTOs
	 *
	 * @param places List<Place>
	 * @return List<PlaceDTO>
	 */
	public List<PlaceDTO> toBasicDTOs(List<Place> places) {
		if (places == null) {
			return new ArrayList<>();
		}
		LOGGER.debug("Mapping places to basic DTOs");
		return places.stream().map(this::toBasicDTO).collect(Collectors.toList());
	}

	/**
	 * Map DTO to place
	 *
	 * @param placeDTO PlaceCreateDTO
	 * @param user     User
	 * @return Place
	 */
	public Place toEntity(PlaceCreateDTO placeDTO, User user) {
		Place place;
		if (placeDTO == null) {
			return null;
		}
		LOGGER.debug("Mapping DTO to place");
		if (!user.getTourist()) {
			// User
			PlaceUser pUser = new PlaceUser();
			pUser.setLatitude(placeDTO.getLatitude());
			pUser.setLongitude(placeDTO.getLongitude());
			pUser.setOwner(user);
			pUser.setVisibility(placeDTO.getVisibility());
			pUser.setType(placeDTO.getType());
			pUser.setTotalComments(0);
			pUser.setRating(0.0f);
			pUser.setTotalPhotos(0);
			pUser.setTitle(placeDTO.getTitle());
			pUser.setDescription(placeDTO.getDescription());
			pUser.setOpeningHours(placeDTO.getOpeningHours());
			pUser.setCreationDate(new Timestamp(System.currentTimeMillis()));
			pUser.setLastUpdate(new Timestamp(System.currentTimeMillis()));
			pUser.setComments(new ArrayList<>());
			pUser.setPhotos(new ArrayList<>());
			place = pUser;
		} else {
			// Tourist office
			PlaceTourist pTourist = new PlaceTourist();
			pTourist.setLatitude(placeDTO.getLatitude());
			pTourist.setLongitude(placeDTO.getLongitude());
			pTourist.setOwner(user);
			pTourist.setVisibility(placeDTO.getVisibility());
			pTourist.setType(placeDTO.getType());
			pTourist.setTotalComments(0);
			pTourist.setRating(0.0f);
			pTourist.setTotalPhotos(0);
			pTourist.setTitle(placeDTO.getTitle());
			pTourist.setDescription(placeDTO.getDescription());
			pTourist.setOpeningHours(placeDTO.getOpeningHours());
			pTourist.setCreationDate(new Timestamp(System.currentTimeMillis()));
			pTourist.setLastUpdate(new Timestamp(System.currentTimeMillis()));
			pTourist.setComments(new ArrayList<>());
			pTourist.setPhotos(new ArrayList<>());
			place = pTourist;
		}
		return place;
	}

	/**
	 * Apply a place update to an existing entity
	 *
	 * @param placeDTO PlaceUpdateDTO
	 * @param place    Place
	 * @return Place
	 */
	public Place applyUpdate(PlaceUpdateDTO placeDTO, Place place) {
		Place result = place;
		if (placeDTO != null && result != null) {
			result.setLatitude(placeDTO.getLatitude());
			result.setLongitude(placeDTO.getLongitude());
			result.setVisibility(placeDTO.getVisibility());
			result.setType(placeDTO.getType());
			result.setTitle(placeDTO.getTitle());
			result.setDescription(placeDTO.getDescription());
			result.setOpeningHours(placeDTO.getOpeningHours());
			result.setLastUpdate(new Timestamp(System.currentTimeMillis()));
		}
		return result;
	}
}
