package fr.stp_ws.application.mapper;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Entity;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;

/**
 * Comment mapper
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class CommentMapper {

	private static final Logger LOGGER = LogManager.getLogger(CommentMapper.class);

	/**
	 * Constructor
	 */
	public CommentMapper() {
		super();
	}

	/**
	 * Map comment to DTO
	 *
	 * @param comment Comment
	 * @return CommentDTO
	 */
	public CommentDTO toDTO(Comment comment) {
		if (comment == null) {
			return null;
		}
		LOGGER.debug("Mapping comment to DTO");
		CommentDTO commentDTO = new CommentDTO();
		commentDTO.setId(comment.getId());
		commentDTO.setRating(comment.getRating());
		commentDTO.setMessage(comment.getMessage());
		commentDTO.setCreationDate(comment.getCreationDate());
		// Get owner (with fallback)
		try {
			commentDTO.setOwner(comment.getOwner().getName());
		} catch (RuntimeException ex) {
			LOGGER.error("Error while retrieving owner for comment");
			commentDTO.setOwner("Unknown user");
		}
		return commentDTO;
	}

	/**
	 * Map comments to DTOs
	 *
	 * @param comments List<Comment>
	 * @return List<CommentDTO>
	 */
	public List<CommentDTO> toDTOs(List<Comment> comments) {
		if (comments == null) {
			return new ArrayList<>();
		}
		LOGGER.debug("Mapping comments to DTOs");
		return comments.stream().map(this::toDTO).collect(Collectors.toList());
	}

	/**
	 * Map DTO to comment
	 *
	 * @param commentDTO CommentCreateDTO
	 * @param user       User
	 * @param entity     Entity
	 * @param type       Class<?>
	 * @return Comment
	 */
	public Comment toEntity(CommentCreateDTO commentDTO, User user, Entity entity, Class<?> type) {
		Comment comment;
		if (commentDTO == null) {
			return null;
		}
		LOGGER.debug("Mapping DTO to comment");
		if (type == Place.class) {
			// Place
			CommentPlace commentPlace = new CommentPlace();
			commentPlace.setOwner(user);
			commentPlace.setRating(commentDTO.getRating());
			commentPlace.setMessage(commentDTO.getMessage());
			commentPlace.setCreationDate(new Timestamp(System.currentTimeMillis()));
			commentPlace.setLastUpdate(new Timestamp(System.currentTimeMillis()));
			commentPlace.setPlace((Place) entity);
			comment = commentPlace;
		} else {
			// Placelist
			CommentPlacelist commentPlacelist = new CommentPlacelist();
			commentPlacelist.setOwner(user);
			commentPlacelist.setRating(commentDTO.getRating());
			commentPlacelist.setMessage(commentDTO.getMessage());
			commentPlacelist.setCreationDate(new Timestamp(System.currentTimeMillis()));
			commentPlacelist.setLastUpdate(new Timestamp(System.currentTimeMillis()));
			commentPlacelist.setPlacelist((Placelist) entity);
			comment = commentPlacelist;
		}
		return comment;
	}
}
