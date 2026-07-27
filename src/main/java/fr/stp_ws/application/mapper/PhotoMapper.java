package fr.stp_ws.application.mapper;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.domain.model.dto.resource.request.PhotoCreateDTO;
import fr.stp_ws.domain.model.dto.resource.response.PhotoDTO;

/**
 * Photo mapper
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class PhotoMapper {

	private static final Logger LOGGER = LogManager.getLogger(PhotoMapper.class);

	/**
	 * Constructor
	 */
	public PhotoMapper() {
		super();
	}

	/**
	 * Map photo to DTO
	 *
	 * @param photo Photo
	 * @return PhotoDTO
	 */
	public PhotoDTO toDTO(Photo photo) {
		if (photo == null) {
			return null;
		}
		LOGGER.debug("Mapping photo to DTO");
		PhotoDTO photoDTO = new PhotoDTO();
		photoDTO.setId(photo.getId());
		photoDTO.setUrl(photo.getUrl());
		photoDTO.setDescription(photo.getDescription());
		photoDTO.setUploadDate(photo.getUploadDate());
		// Get place ID (with fallback)
		try {
			photoDTO.setPlaceId(photo.getPlace().getId());
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving place for photo");
			photoDTO.setPlaceId(-1);
		}
		return photoDTO;
	}

	/**
	 * Map photos to DTOs
	 *
	 * @param photos List<Photo>
	 * @return List<PhotoDTO>
	 */
	public List<PhotoDTO> toDTOs(List<Photo> photos) {
		if (photos == null) {
			return new ArrayList<>();
		}
		LOGGER.debug("Mapping photos to DTOs");
		return photos.stream().map(this::toDTO).collect(Collectors.toList());
	}

	/**
	 * Map DTO to photo
	 *
	 * @param photoDTO PhotoCreateDTO
	 * @param place    Place
	 * @return Photo
	 */
	public Photo toEntity(PhotoCreateDTO photoDTO, Place place) {
		if (photoDTO == null) {
			return null;
		}
		LOGGER.debug("Mapping DTO to photo");
		Photo photo = new Photo();
		photo.setPlace(place);
		photo.setUrl(photoDTO.getUrl());
		photo.setDescription(photoDTO.getDescription());
		photo.setUploadDate(new Timestamp(System.currentTimeMillis()));
		return photo;
	}
}
