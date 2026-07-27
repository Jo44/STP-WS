package fr.stp_ws.application.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.mapper.CommentMapper;
import fr.stp_ws.application.mapper.PlaceMapper;
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlacelistDTO;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;
import jakarta.inject.Inject;

/**
 * Placelist enrichment service
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PlacelistEnrichmentService {

	private static final Logger LOGGER = LogManager.getLogger(PlacelistEnrichmentService.class);
	private final PlaceMapper placeMapper;
	private final CommentMapper commentMapper;

	/**
	 * Constructor
	 * 
	 * @param commentMapper CommentMapper
	 * @param placeMapper   PlaceMapper
	 */
	@Inject
	public PlacelistEnrichmentService(CommentMapper commentMapper, PlaceMapper placeMapper) {
		this.commentMapper = commentMapper;
		this.placeMapper = placeMapper;
	}

	/**
	 * Enrich placelist DTO with comments (according to the specified mode)
	 *
	 * @param placelist    Placelist
	 * @param placelistDTO PlacelistDTO
	 * @param commentMode  CommentMode
	 */
	public void enrichWithComments(Placelist placelist, PlacelistDTO placelistDTO, CommentMode commentMode) {
		LOGGER.debug("Enriching placelist with comments");
		try {
			if (commentMode != CommentMode.NONE && placelist.getComments() != null) {
				placelistDTO.setComments(getTopComments(placelist.getComments(), 3));
			} else {
				placelistDTO.setComments(new ArrayList<>());
			}
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving comments for placelist : {}", ex.getMessage());
			placelistDTO.setComments(new ArrayList<>());
		}
	}

	/**
	 * Enrich placelist DTO with places (according to the specified mode)
	 *
	 * @param placelist     Placelist
	 * @param placelistDTO  PlacelistDTO
	 * @param placelistMode PlacelistMode
	 */
	public void enrichWithPlaces(Placelist placelist, PlacelistDTO placelistDTO, PlacelistMode placelistMode) {
		LOGGER.debug("Enriching placelist with places");
		try {
			if (placelistMode == PlacelistMode.WITH_PLACES && placelist.getPlaces() != null) {
				placelistDTO.setPlaces(placeMapper.toBasicDTOs(placelist.getPlaces()));
			} else {
				placelistDTO.setPlaces(new ArrayList<>());
			}
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving places for placelist : {}", ex.getMessage());
			placelistDTO.setPlaces(new ArrayList<>());
		}
	}

	/**
	 * Get X most recent comments from a placelist
	 *
	 * @param comments List<CommentPlacelist>
	 * @param limit    int
	 * @return List<CommentDTO>
	 */
	public List<CommentDTO> getTopComments(List<CommentPlacelist> comments, int limit) {
		if (comments == null || comments.isEmpty()) {
			return new ArrayList<>();
		}
		return comments.stream().sorted(Comparator.comparing(CommentPlacelist::getCreationDate).reversed()).limit(limit)
				.map(comment -> commentMapper.toDTO(comment)).collect(Collectors.toList());
	}
}
