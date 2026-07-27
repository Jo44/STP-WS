package fr.stp_ws.presentation.endpoint;

import java.io.InputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import fr.stp_ws.application.usecase.inter.IBugReportUC;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.miscellaneous.BugReportResponse;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.security.SecurityContextUser;
import fr.stp_ws.presentation.validation.validator.BugReportValidator;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

/**
 * Bug report endpoint
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Path("/bug-report")
@Consumes(MediaType.MULTIPART_FORM_DATA)
@Produces(MediaType.APPLICATION_JSON)
public class BugReportEndpoint extends AbstractEndpoint {

	private static final Logger LOGGER = LogManager.getLogger(BugReportEndpoint.class);
	@Context
	private SecurityContext securityContext;
	private final BugReportValidator validator;
	private final IBugReportUC bugReportUC;

	/**
	 * Constructor
	 *
	 * @param validator   BugReportValidator
	 * @param bugReportUC IBugReportUC
	 */
	@Inject
	public BugReportEndpoint(BugReportValidator validator, IBugReportUC bugReportUC) {
		super();
		this.validator = validator;
		this.bugReportUC = bugReportUC;
	}

	/**
	 * Collect bug report
	 *
	 * @param logFile     InputStream
	 * @param logDetail   FormDataContentDisposition
	 * @param description String
	 * @return BugReportResponse
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint : /bug-report
	@POST
	public BugReportResponse collectBugReport(@FormDataParam("log_file") InputStream logFile,
			@FormDataParam("log_file") FormDataContentDisposition logDetail,
			@FormDataParam("description") String description) throws FunctionalException, TechnicalException {
		LOGGER.info("Bug Report Endpoint --> [POST] - /bug-report");
		return execute(LOGGER, () -> {
			BugReportResponse response = new BugReportResponse();
			// Retrieve user ID
			Integer userId = SecurityContextUser.getUserID(securityContext);
			// Retrieve log name
			String logName = logDetail != null ? logDetail.getFileName() : null;
			// Check request
			check(validator.validate(logFile, logName, description), ErrorCode.INVALID_REQUEST,
					"Bug report is not valid");
			// Collect bug report
			response = bugReportUC.collectBugReport(userId, logFile, logName, description);
			// Return response
			return response;
		});
	}
}
