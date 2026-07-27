package fr.stp_ws.data.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.query.Query;

import fr.stp_ws.application.repository.ICommentRepo;
import fr.stp_ws.config.Hibernate;
import fr.stp_ws.config.Settings;
import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.service.LoadingService;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.NotExistCommentException;
import fr.stp_ws.domain.exception.NotExistPlaceException;
import fr.stp_ws.domain.exception.NotExistPlacelistException;
import fr.stp_ws.domain.exception.TechnicalException;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;

/**
 * Comment repository implementation
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class CommentRepo implements ICommentRepo {

	private static final Logger LOGGER = LogManager.getLogger(CommentRepo.class);
	private final Hibernate hibernate;
	private final LoadingService loadingService;
	private final String placeGetAll;
	private final String placelistGetAll;
	private final String placeGetOne;
	private final String placelistGetOne;
	private final String placeCount;
	private final String placelistCount;
	private final String placeRatingAvg;
	private final String placelistRatingAvg;

	/**
	 * Constructor
	 *
	 * @param hibernate      Hibernate
	 * @param loadingService LoadingService
	 * @param settings       Settings
	 */
	@Inject
	public CommentRepo(Hibernate hibernate, LoadingService loadingService, Settings settings) {
		super();
		this.hibernate = hibernate;
		this.loadingService = loadingService;
		// Load SQL requests from settings
		placeGetAll = settings.getString("sql.com.pl.get.all");
		placelistGetAll = settings.getString("sql.com.pll.get.all");
		placeGetOne = settings.getString("sql.com.pl.get.one");
		placelistGetOne = settings.getString("sql.com.pll.get.one");
		placeCount = settings.getString("sql.com.pl.count");
		placelistCount = settings.getString("sql.com.pll.count");
		placeRatingAvg = settings.getString("sql.com.pl.rating.avg");
		placelistRatingAvg = settings.getString("sql.com.pll.rating.avg");
	}

	/* Comment - Get */

	/**
	 * Get all comments
	 *
	 * @param entityId Integer
	 * @param owner    Integer
	 * @param type     Class<?>
	 * @return List<Comment>
	 * @throws TechnicalException
	 */
	@Override
	public List<Comment> getAll(Integer entityId, Integer owner, Class<?> type) throws TechnicalException {
		List<Comment> comments = new ArrayList<>();
		Session session = hibernate.openSession();
		try {
			// Determine SQL request to use
			String queryString = isPlace(type) ? placeGetAll : placelistGetAll;
			// Determine return type
			Class<? extends Comment> returnType = isPlace(type) ? CommentPlace.class : CommentPlacelist.class;
			// Create query
			@SuppressWarnings("unchecked")
			Query<Comment> query = (Query<Comment>) session.createQuery(queryString, returnType);
			query.setParameter("id", entityId);
			query.setParameter("owner", owner);
			query.setMaxResults(10000);
			// Retrieve comments
			List<Comment> commentsResult = query.getResultList();
			// Load associations for each comment
			for (Comment comment : commentsResult) {
				loadingService.loadCommentAssociations(comment);
			}
			// Add comments
			comments.addAll(commentsResult);
			// Sort comments
			comments.sort(Comparator.comparing(Comment::getCreationDate).reversed());
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Comments retrieved successfully");
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while retrieving comments : {}", pex.getMessage());
			throw new TechnicalException("Unable to get comments");
		}
		return comments;
	}

	/**
	 * Get a comment
	 *
	 * @param commentId Integer
	 * @param entityId  Integer
	 * @param type      Class<?>
	 * @return Comment
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public Comment get(Integer commentId, Integer entityId, Class<?> type)
			throws FunctionalException, TechnicalException {
		Comment comment = null;
		Session session = hibernate.openSession();
		try {
			// Retrieve comment
			comment = getScopedComment(session, commentId, entityId, type);
			// Load associations of comment
			loadingService.loadCommentAssociations(comment);
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Comment retrieved successfully");
		} catch (FunctionalException fex) {
			hibernate.rollback(session);
			LOGGER.error("Error while retrieving comment : {}", fex.getMessage());
			throw fex;
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while retrieving comment : {}", pex.getMessage());
			throw new TechnicalException("Unable to get comment");
		}
		return comment;
	}

	/**
	 * Get a scoped comment from its parent entity
	 *
	 * @param session   Session
	 * @param commentId Integer
	 * @param entityId  Integer
	 * @param type      Class<?>
	 * @return Comment
	 * @throws NotExistCommentException
	 */
	private Comment getScopedComment(Session session, Integer commentId, Integer entityId, Class<?> type)
			throws NotExistCommentException {
		Comment comment = null;
		// Determine SQL request to use
		String queryString = isPlace(type) ? placeGetOne : placelistGetOne;
		// Determine return type
		Class<? extends Comment> returnType = isPlace(type) ? CommentPlace.class : CommentPlacelist.class;
		// Create query
		Query<? extends Comment> query = session.createQuery(queryString, returnType);
		query.setParameter("entityId", entityId);
		query.setParameter("commentId", commentId);
		// Retrieve comments
		List<? extends Comment> comments = query.getResultList();
		// Check if the comment exists
		if (comments.isEmpty()) {
			throw new NotExistCommentException("Comment does not exist");
		}
		// Return the comment
		comment = comments.get(0);
		return comment;
	}

	/* Comment - Add / Delete */

	/**
	 * Add a comment
	 *
	 * @param entityId Integer
	 * @param comment  Comment
	 * @param type     Class<?>
	 * @return Comment
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public Comment add(Integer entityId, Comment comment, Class<?> type)
			throws FunctionalException, TechnicalException {
		Session session = hibernate.openSession();
		try {
			// Retrieve entity
			Object entity = isPlace(type) ? session.find(Place.class, entityId)
					: session.find(Placelist.class, entityId);
			if (entity == null) {
				if (isPlace(type)) {
					throw new NotExistPlaceException("Place does not exist");
				} else {
					throw new NotExistPlacelistException("Placelist does not exist");
				}
			}
			// Calculate new total comments
			Integer newTotal = calculateNewTotal(entity, type, true);
			// Calculate new average rating
			Float newRating = calculateNewRating(session, entityId, comment.getRating(), type, true);
			// Save comment
			session.persist(comment);
			// Update entity
			if (isPlace(type)) {
				((Place) entity).setTotalComments(newTotal);
				((Place) entity).setRating(newRating);
			} else {
				((Placelist) entity).setTotalComments(newTotal);
				((Placelist) entity).setRating(newRating);
			}
			// Save entity
			session.merge(entity);
			// Load associations of comment
			loadingService.loadCommentAssociations(comment);
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Comment added successfully");
		} catch (FunctionalException fex) {
			hibernate.rollback(session);
			LOGGER.error("Error while adding comment : {}", fex.getMessage());
			throw fex;
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while adding comment : {}", pex.getMessage());
			throw new TechnicalException("Unable to add comment");
		}
		return comment;
	}

	/**
	 * Delete a comment
	 *
	 * @param commentId Integer
	 * @param entityId  Integer
	 * @param type      Class<?>
	 * @return Comment
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	@Override
	public Comment delete(Integer commentId, Integer entityId, Class<?> type)
			throws FunctionalException, TechnicalException {
		Comment deletedComment = null;
		Session session = hibernate.openSession();
		try {
			// Retrieve comment
			Comment comment = getScopedComment(session, commentId, entityId, type);
			// Retrieve associated entity
			Object entity = isPlace(type) ? ((CommentPlace) comment).getPlace()
					: ((CommentPlacelist) comment).getPlacelist();
			// Calculate new total comments
			Integer newTotal = calculateNewTotal(entity, type, false);
			// Calculate new average rating
			Float newRating = calculateNewRating(session,
					isPlace(type) ? ((Place) entity).getId() : ((Placelist) entity).getId(), comment.getRating(), type,
					false);
			// Delete comment
			deletedComment = comment;
			session.remove(comment);
			// Update entity
			if (isPlace(type)) {
				((Place) entity).setTotalComments(newTotal);
				((Place) entity).setRating(newRating);
			} else {
				((Placelist) entity).setTotalComments(newTotal);
				((Placelist) entity).setRating(newRating);
			}
			// Save entity
			session.merge(entity);
			// Load associations of comment
			loadingService.loadCommentAssociations(deletedComment);
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Comment deleted successfully");
		} catch (FunctionalException fex) {
			hibernate.rollback(session);
			LOGGER.error("Error while deleting comment : {}", fex.getMessage());
			throw fex;
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while deleting comment : {}", pex.getMessage());
			throw new TechnicalException("Unable to delete comment");
		}
		return deletedComment;
	}

	/* Comment - Count */

	/**
	 * Check if the user has already commented the entity
	 *
	 * @param entityId Integer
	 * @param userId   Integer
	 * @param type     Class<?>
	 * @return Boolean
	 * @throws TechnicalException
	 */
	@Override
	public Boolean hasCommented(Integer entityId, Integer userId, Class<?> type) throws TechnicalException {
		boolean hasCommented = true;
		Session session = hibernate.openSession();
		try {
			// Determine SQL request to use
			Query<Long> query;
			if (isPlace(type)) {
				query = session.createQuery(placeCount, Long.class);
				query.setParameter("placeId", entityId);
			} else {
				query = session.createQuery(placelistCount, Long.class);
				query.setParameter("placelistId", entityId);
			}
			query.setParameter("userId", userId);
			// Retrieve comment count
			Long count = query.getSingleResult();
			// Determine if the user has already commented
			hasCommented = count > 0;
			// Commit
			hibernate.commit(session);
			LOGGER.debug("Checked if user has already commented successfully");
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			LOGGER.error("Error while checking if user has already commented : {}", pex.getMessage());
			throw new TechnicalException("Unable to check if user has already commented");
		}
		return hasCommented;
	}

	/* Comment - Total / Rating / Type */

	/**
	 * Calculate the new total comments of the entity after adding or deleting a
	 * comment
	 *
	 * @param entity Object
	 * @param type   Class<?>
	 * @param adding boolean
	 * @return Integer
	 */
	private Integer calculateNewTotal(Object entity, Class<?> type, boolean adding) {
		Integer currentTotal;
		if (isPlace(type)) {
			// Place
			currentTotal = ((Place) entity).getTotalComments();
		} else {
			// Placelist
			currentTotal = ((Placelist) entity).getTotalComments();
		}
		currentTotal = currentTotal != null ? currentTotal : 0;
		return adding ? currentTotal + 1 : Math.max(0, currentTotal - 1);
	}

	/**
	 * Calculate the new average rating of the entity after adding or deleting a
	 * comment
	 *
	 * @param session  Session
	 * @param entityId Integer
	 * @param rating   Float
	 * @param type     Class<?>
	 * @param isAdd    boolean
	 * @return Float
	 */
	private Float calculateNewRating(Session session, Integer entityId, Float rating, Class<?> type, boolean isAdd) {
		Float newRating = 0.0f;
		// Retrieve comment count and average rating of entity
		String queryString = isPlace(type) ? placeRatingAvg : placelistRatingAvg;
		Query<Object[]> query = session.createQuery(queryString, Object[].class);
		query.setParameter(isPlace(type) ? "placeId" : "placelistId", entityId);
		Object[] result = query.getSingleResult();
		// Extract count and average rating
		Long count = (Long) result[0];
		Double avgRating = (Double) result[1];
		// Calculate new average rating
		if (isAdd) {
			// When adding a comment
			if (count == 0) {
				// If first comment, the average rating becomes the rating of the comment
				newRating = rating;
			} else {
				// Otherwise, calculate the new average rating
				newRating = (float) ((avgRating * count + rating) / (count + 1));
			}
		} else {
			// When deleting a comment
			if (count <= 1) {
				// If it was the only comment, the average rating becomes 0
				newRating = 0.0f;
			} else {
				// Otherwise, calculate the new average rating
				newRating = (float) ((avgRating * count - rating) / (count - 1));
			}
		}
		// Return new average rating
		return newRating;
	}

	/**
	 * Check if the type is Place
	 *
	 * @param type Class<?>
	 * @return boolean
	 */
	private boolean isPlace(Class<?> type) {
		return type == Place.class;
	}
}
