package fr.stp_ws.application.repository;

import java.util.List;

import fr.stp_ws.data.model.Comment;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;

/**
 * Comment repository interface
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public interface ICommentRepo {

	/**
	 * Get all comments
	 *
	 * @param entityId Integer
	 * @param owner    Integer
	 * @param type     Class<?>
	 * @return List<Comment>
	 * @throws TechnicalException
	 */
	public List<Comment> getAll(Integer entityId, Integer owner, Class<?> type) throws TechnicalException;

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
	public Comment get(Integer commentId, Integer entityId, Class<?> type)
			throws FunctionalException, TechnicalException;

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
	public Comment add(Integer entityId, Comment comment, Class<?> type) throws FunctionalException, TechnicalException;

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
	public Comment delete(Integer commentId, Integer entityId, Class<?> type)
			throws FunctionalException, TechnicalException;

	/**
	 * Check if the user has already commented
	 *
	 * @param entityId Integer
	 * @param userId   Integer
	 * @param type     Class<?>
	 * @return Boolean
	 * @throws TechnicalException
	 */
	public Boolean hasCommented(Integer entityId, Integer userId, Class<?> type) throws TechnicalException;
}
