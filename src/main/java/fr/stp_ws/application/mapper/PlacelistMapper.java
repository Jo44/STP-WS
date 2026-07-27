package fr.stp_ws.application.mapper;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.service.PlacelistEnrichmentService;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.PlacelistTourist;
import fr.stp_ws.data.model.PlacelistUser;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlacelistDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;
import jakarta.inject.Inject;

/**
 * Placelist mapper
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PlacelistMapper {

	private static final Logger LOGGER = LogManager.getLogger(PlacelistMapper.class);
	private final PlacelistEnrichmentService enrichmentService;

	/**
	 * Constructor
	 * 
	 * @param enrichmentService PlacelistEnrichmentService
	 */
	@Inject
	public PlacelistMapper(PlacelistEnrichmentService enrichmentService) {
		this.enrichmentService = enrichmentService;
	}

	/**
	 * Map placelist to full DTO
	 *
	 * @param placelist     Placelist
	 * @param placelistMode PlacelistMode
	 * @param commentMode   CommentMode
	 * @return PlacelistDTO
	 */
	public PlacelistDTO toFullDTO(Placelist placelist, PlacelistMode placelistMode, CommentMode commentMode) {
		if (placelist == null) {
			return null;
		}
		LOGGER.debug("Mapping placelist to full DTO");
		PlacelistDTO placelistDTO = new PlacelistDTO();
		placelistDTO.setId(placelist.getId());
		placelistDTO.setVisibility(placelist.getVisibility());
		placelistDTO.setType(placelist.getType());
		placelistDTO.setTotalComments(placelist.getTotalComments());
		placelistDTO.setRating(placelist.getRating());
		placelistDTO.setTotalPlaces(placelist.getTotalPlaces());
		placelistDTO.setTitle(placelist.getTitle());
		placelistDTO.setDescription(placelist.getDescription());
		placelistDTO.setCreationDate(placelist.getCreationDate());
		placelistDTO.setLastUpdate(placelist.getLastUpdate());
		// Get owner and category (with fallback)
		try {
			placelistDTO.setOwner(placelist.getOwner().getName());
			placelistDTO.setCategory(placelist.getOwner().getTourist() ? EntityCategory.TOURIST : EntityCategory.USER);
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving owner for placelist");
			placelistDTO.setOwner("Unknown user");
			placelistDTO.setCategory(EntityCategory.USER);
		}
		// Enrich with comments
		enrichmentService.enrichWithComments(placelist, placelistDTO, commentMode);
		// Enrich with places
		enrichmentService.enrichWithPlaces(placelist, placelistDTO, placelistMode);
		return placelistDTO;
	}

	/**
	 * Map placelist to basic DTO
	 *
	 * @param placelist Placelist
	 * @return PlacelistDTO
	 */
	public PlacelistDTO toBasicDTO(Placelist placelist) {
		if (placelist == null) {
			return null;
		}
		LOGGER.debug("Mapping placelist to basic DTO");
		PlacelistDTO placelistDTO = new PlacelistDTO();
		placelistDTO.setId(placelist.getId());
		placelistDTO.setVisibility(placelist.getVisibility());
		placelistDTO.setType(placelist.getType());
		placelistDTO.setTotalComments(placelist.getTotalComments());
		placelistDTO.setRating(placelist.getRating());
		placelistDTO.setTotalPlaces(placelist.getTotalPlaces());
		placelistDTO.setTitle(placelist.getTitle());
		placelistDTO.setDescription(placelist.getDescription());
		placelistDTO.setCreationDate(placelist.getCreationDate());
		placelistDTO.setLastUpdate(placelist.getLastUpdate());
		// Get owner and category (with fallback)
		try {
			placelistDTO.setOwner(placelist.getOwner().getName());
			placelistDTO.setCategory(placelist.getOwner().getTourist() ? EntityCategory.TOURIST : EntityCategory.USER);
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving owner for placelist");
			placelistDTO.setOwner("Unknown user");
			placelistDTO.setCategory(EntityCategory.USER);
		}
		placelistDTO.setComments(new ArrayList<>());
		placelistDTO.setPlaces(new ArrayList<>());
		return placelistDTO;
	}

	/**
	 * Map placelists to full DTOs
	 *
	 * @param placelists    List<Placelist>
	 * @param placelistMode PlacelistMode
	 * @param commentMode   CommentMode
	 * @return List<PlacelistDTO>
	 */
	public List<PlacelistDTO> toFullDTOs(List<Placelist> placelists, PlacelistMode placelistMode,
			CommentMode commentMode) {
		if (placelists == null) {
			return new ArrayList<>();
		}
		LOGGER.debug("Mapping placelists to full DTOs");
		return placelists.stream().map(placelist -> toFullDTO(placelist, placelistMode, commentMode))
				.collect(Collectors.toList());
	}

	/**
	 * Map placelists to basic DTOs
	 *
	 * @param placelists List<Placelist>
	 * @return List<PlacelistDTO>
	 */
	public List<PlacelistDTO> toBasicDTOs(List<Placelist> placelists) {
		if (placelists == null) {
			return new ArrayList<>();
		}
		LOGGER.debug("Mapping placelists to basic DTOs");
		return placelists.stream().map(this::toBasicDTO).collect(Collectors.toList());
	}

	/**
	 * Map DTO to placelist
	 *
	 * @param placelistDTO PlacelistCreateDTO
	 * @param user         User
	 * @return Placelist
	 */
	public Placelist toEntity(PlacelistCreateDTO placelistDTO, User user) {
		Placelist placelist;
		if (placelistDTO == null) {
			return null;
		}
		LOGGER.debug("Mapping DTO to placelist");
		if (!user.getTourist()) {
			// User
			PlacelistUser plUser = new PlacelistUser();
			plUser.setOwner(user);
			plUser.setVisibility(placelistDTO.getVisibility());
			plUser.setType(placelistDTO.getType());
			plUser.setTotalComments(0);
			plUser.setRating(0.0f);
			plUser.setTotalPlaces(0);
			plUser.setTitle(placelistDTO.getTitle());
			plUser.setDescription(placelistDTO.getDescription());
			plUser.setCreationDate(new Timestamp(System.currentTimeMillis()));
			plUser.setLastUpdate(new Timestamp(System.currentTimeMillis()));
			plUser.setComments(new ArrayList<>());
			plUser.setPlaces(new ArrayList<>());
			placelist = plUser;
		} else {
			// Tourist office
			PlacelistTourist plTourist = new PlacelistTourist();
			plTourist.setOwner(user);
			plTourist.setVisibility(placelistDTO.getVisibility());
			plTourist.setType(placelistDTO.getType());
			plTourist.setTotalComments(0);
			plTourist.setRating(0.0f);
			plTourist.setTotalPlaces(0);
			plTourist.setTitle(placelistDTO.getTitle());
			plTourist.setDescription(placelistDTO.getDescription());
			plTourist.setCreationDate(new Timestamp(System.currentTimeMillis()));
			plTourist.setLastUpdate(new Timestamp(System.currentTimeMillis()));
			plTourist.setComments(new ArrayList<>());
			plTourist.setPlaces(new ArrayList<>());
			placelist = plTourist;
		}
		return placelist;
	}

	/**
	 * Apply a placelist update to an existing entity
	 *
	 * @param placelistDTO PlacelistUpdateDTO
	 * @param placelist    Placelist
	 * @return Placelist
	 */
	public Placelist applyUpdate(PlacelistUpdateDTO placelistDTO, Placelist placelist) {
		Placelist result = placelist;
		if (placelistDTO != null && result != null) {
			result.setVisibility(placelistDTO.getVisibility());
			result.setType(placelistDTO.getType());
			result.setTitle(placelistDTO.getTitle());
			result.setDescription(placelistDTO.getDescription());
			result.setLastUpdate(new Timestamp(System.currentTimeMillis()));
		}
		return result;
	}
}
