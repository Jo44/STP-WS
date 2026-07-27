package fr.stp_ws.presentation.endpoint;

import org.apache.logging.log4j.Logger;

import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.exception.InvalidRequestException;

/**
 * Abstract endpoint
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public abstract class AbstractEndpoint {

	/**
	 * Constructor
	 */
	protected AbstractEndpoint() {
		super();
	}

	/**
	 * Functional interface for endpoint actions
	 *
	 * @param <T> T
	 */
	@FunctionalInterface
	protected interface EndpointAction<T> {

		/**
		 * Execute the endpoint action
		 *
		 * @return T
		 * @throws Exception
		 */
		T execute() throws Exception;
	}

	/**
	 * Execute endpoint action
	 *
	 * @param <T>    T
	 * @param logger Logger
	 * @param action EndpointAction<T>
	 * @return T
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	protected <T> T execute(Logger logger, EndpointAction<T> action) throws FunctionalException, TechnicalException {
		try {
			return action.execute();
		} catch (FunctionalException | TechnicalException cex) {
			logger.error(cex.getMessage() != null ? cex.getMessage() : "Unknown error");
			throw cex;
		} catch (Exception ex) {
			logger.error(ex.getMessage() != null ? ex.getMessage() : "Unknown error");
			throw new TechnicalException("An unexpected error occurred");
		}
	}

	/**
	 * Check endpoint request
	 *
	 * @param fieldErrorCollector FieldErrorCollector
	 * @param errorCode           ErrorCode
	 * @param message             String
	 * @throws InvalidRequestException
	 */
	protected void check(FieldErrorCollector fieldErrorCollector, ErrorCode errorCode, String message)
			throws InvalidRequestException {
		if (fieldErrorCollector == null || !fieldErrorCollector.isValid()) {
			throw new InvalidRequestException(message, errorCode,
					fieldErrorCollector != null ? fieldErrorCollector.getErrors() : null);
		}
	}
}
