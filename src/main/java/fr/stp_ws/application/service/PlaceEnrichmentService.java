package fr.stp_ws.application.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.mapper.CommentMapper;
import fr.stp_ws.application.mapper.PhotoMapper;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.PhotoDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import jakarta.inject.Inject;

/**
 * Place enrichment service
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PlaceEnrichmentService {

	private static final Logger LOGGER = LogManager.getLogger(PlaceEnrichmentService.class);
	private final CommentMapper commentMapper;
	private final PhotoMapper photoMapper;

	/**
	 * Constructor
	 * 
	 * @param commentMapper CommentMapper
	 * @param photoMapper   PhotoMapper
	 */
	@Inject
	public PlaceEnrichmentService(CommentMapper commentMapper, PhotoMapper photoMapper) {
		this.commentMapper = commentMapper;
		this.photoMapper = photoMapper;
	}

	/**
	 * Enrich place DTO with comments (according to the specified mode)
	 *
	 * @param place       Place
	 * @param placeDTO    PlaceDTO
	 * @param commentMode CommentMode
	 */
	public void enrichWithComments(Place place, PlaceDTO placeDTO, CommentMode commentMode) {
		LOGGER.debug("Enriching place with comments");
		try {
			if (commentMode != CommentMode.NONE && place.getComments() != null) {
				placeDTO.setComments(getTopComments(place.getComments(), 3));
			} else {
				placeDTO.setComments(new ArrayList<>());
			}
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving comments for place : {}", ex.getMessage());
			placeDTO.setComments(new ArrayList<>());
		}
	}

	/**
	 * Enrich place DTO with photos (according to the specified mode)
	 *
	 * @param place     Place
	 * @param placeDTO  PlaceDTO
	 * @param photoMode PhotoMode
	 */
	public void enrichWithPhotos(Place place, PlaceDTO placeDTO, PhotoMode photoMode) {
		LOGGER.debug("Enriching place with photos");
		try {
			if (photoMode != PhotoMode.NONE && place.getPhotos() != null) {
				placeDTO.setPhotos(getTopPhotos(place.getPhotos(), 3));
			} else {
				placeDTO.setPhotos(new ArrayList<>());
			}
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving photos for place : {}", ex.getMessage());
			placeDTO.setPhotos(new ArrayList<>());
		}
	}

	/**
	 * Get X most recent comments from a place
	 *
	 * @param comments List<CommentPlace>
	 * @param limit    int
	 * @return List<CommentDTO>
	 */
	public List<CommentDTO> getTopComments(List<CommentPlace> comments, int limit) {
		if (comments == null || comments.isEmpty()) {
			return new ArrayList<>();
		}
		return comments.stream().sorted(Comparator.comparing(CommentPlace::getCreationDate).reversed()).limit(limit)
				.map(comment -> commentMapper.toDTO(comment)).collect(Collectors.toList());
	}

	/**
	 * Get X most recent photos from a place
	 *
	 * @param photos List<Photo>
	 * @param limit  int
	 * @return List<PhotoDTO>
	 */
	public List<PhotoDTO> getTopPhotos(List<Photo> photos, int limit) {
		if (photos == null || photos.isEmpty()) {
			return new ArrayList<>();
		}
		return photos.stream().sorted(Comparator.comparing(Photo::getUploadDate).reversed()).limit(limit)
				.map(photo -> photoMapper.toDTO(photo)).collect(Collectors.toList());
	}
}
