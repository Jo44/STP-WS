package fr.stp_ws;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.glassfish.jersey.server.ResourceConfig;

import fr.stp_ws.application.config.ILimitsProvider;
import fr.stp_ws.application.mapper.CommentMapper;
import fr.stp_ws.application.mapper.CountMapper;
import fr.stp_ws.application.mapper.PhotoMapper;
import fr.stp_ws.application.mapper.PlaceMapper;
import fr.stp_ws.application.mapper.PlacelistMapper;
import fr.stp_ws.application.mapper.UserMapper;
import fr.stp_ws.application.repository.IBugReportRepo;
import fr.stp_ws.application.repository.ICommentRepo;
import fr.stp_ws.application.repository.IPhotoRepo;
import fr.stp_ws.application.repository.IPlaceRepo;
import fr.stp_ws.application.repository.IPlacelistRepo;
import fr.stp_ws.application.repository.IUserRepo;
import fr.stp_ws.application.security.ITokenService;
import fr.stp_ws.application.service.PlaceEnrichmentService;
import fr.stp_ws.application.service.PlaceService;
import fr.stp_ws.application.service.PlacelistEnrichmentService;
import fr.stp_ws.application.service.PlacelistService;
import fr.stp_ws.application.usecase.impl.AuthUC;
import fr.stp_ws.application.usecase.impl.BugReportUC;
import fr.stp_ws.application.usecase.impl.PlaceUC;
import fr.stp_ws.application.usecase.impl.PlacelistUC;
import fr.stp_ws.application.usecase.inter.IAuthUC;
import fr.stp_ws.application.usecase.inter.IBugReportUC;
import fr.stp_ws.application.usecase.inter.IPlaceUC;
import fr.stp_ws.application.usecase.inter.IPlacelistUC;
import fr.stp_ws.config.Hibernate;
import fr.stp_ws.config.Settings;
import fr.stp_ws.data.config.LimitsProvider;
import fr.stp_ws.data.repository.BugReportRepo;
import fr.stp_ws.data.repository.CommentRepo;
import fr.stp_ws.data.repository.PhotoRepo;
import fr.stp_ws.data.repository.PlaceRepo;
import fr.stp_ws.data.repository.PlacelistRepo;
import fr.stp_ws.data.repository.UserRepo;
import fr.stp_ws.data.security.TokenService;
import fr.stp_ws.data.service.LoadingService;
import fr.stp_ws.presentation.endpoint.AuthEndpoint;
import fr.stp_ws.presentation.endpoint.BugReportEndpoint;
import fr.stp_ws.presentation.endpoint.PlaceEndpoint;
import fr.stp_ws.presentation.endpoint.PlacelistEndpoint;
import fr.stp_ws.presentation.validation.validator.AuthValidator;
import fr.stp_ws.presentation.validation.validator.BugReportValidator;
import fr.stp_ws.presentation.validation.validator.CommentValidator;
import fr.stp_ws.presentation.validation.validator.ParameterValidator;
import fr.stp_ws.presentation.validation.validator.PhotoValidator;
import fr.stp_ws.presentation.validation.validator.PlaceValidator;
import fr.stp_ws.presentation.validation.validator.PlacelistValidator;
import jakarta.inject.Singleton;
import jakarta.ws.rs.ApplicationPath;

/**
 * Save the Place - WebService - {STP-WS}
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Singleton
@ApplicationPath("/api")
public class Application extends ResourceConfig {

	private static final Logger LOGGER = LogManager.getLogger(Application.class);

	/**
	 * Constructor
	 */
	public Application() {

		// Save the Place - WebService
		LOGGER.info("#############################################");
		LOGGER.info("Save the Place - WebService {STP-WS}");
		LOGGER.info("#############################################");
		LOGGER.info("Configuring dependency injection");

		// Register packages to scan
		LOGGER.info("Registering packages to scan");
		packages("fr.stp_ws.presentation.endpoint");
		packages("fr.stp_ws.presentation.filter");
		packages("fr.stp_ws.presentation.mapper");

		// Register Jersey features
		LOGGER.info("Registering Jersey features");
		register(MultiPartFeature.class);

		// Register dependency injection configuration
		register(new AbstractBinder() {

			/**
			 * Configure dependency bindings
			 */
			@Override
			protected void configure() {

				LOGGER.info("Registering classes for injection");

				// Configuration
				bind(Settings.class).to(Settings.class).in(Singleton.class);
				bind(Hibernate.class).to(Hibernate.class).in(Singleton.class);
				bind(LimitsProvider.class).to(ILimitsProvider.class).in(Singleton.class);

				// Mappers
				bind(CommentMapper.class).to(CommentMapper.class).in(Singleton.class);
				bind(CountMapper.class).to(CountMapper.class).in(Singleton.class);
				bind(PhotoMapper.class).to(PhotoMapper.class).in(Singleton.class);
				bind(PlaceMapper.class).to(PlaceMapper.class).in(Singleton.class);
				bind(PlacelistMapper.class).to(PlacelistMapper.class).in(Singleton.class);
				bind(UserMapper.class).to(UserMapper.class).in(Singleton.class);

				// Services
				bind(PlaceEnrichmentService.class).to(PlaceEnrichmentService.class).in(Singleton.class);
				bind(PlacelistEnrichmentService.class).to(PlacelistEnrichmentService.class).in(Singleton.class);
				bind(PlaceService.class).to(PlaceService.class).in(Singleton.class);
				bind(PlacelistService.class).to(PlacelistService.class).in(Singleton.class);
				bind(LoadingService.class).to(LoadingService.class).in(Singleton.class);
				bind(TokenService.class).to(ITokenService.class).in(Singleton.class);

				// Repositories
				bind(BugReportRepo.class).to(IBugReportRepo.class).in(Singleton.class);
				bind(CommentRepo.class).to(ICommentRepo.class).in(Singleton.class);
				bind(PhotoRepo.class).to(IPhotoRepo.class).in(Singleton.class);
				bind(PlaceRepo.class).to(IPlaceRepo.class).in(Singleton.class);
				bind(PlacelistRepo.class).to(IPlacelistRepo.class).in(Singleton.class);
				bind(UserRepo.class).to(IUserRepo.class).in(Singleton.class);

				// Use-cases
				bind(AuthUC.class).to(IAuthUC.class).in(Singleton.class);
				bind(BugReportUC.class).to(IBugReportUC.class).in(Singleton.class);
				bind(PlaceUC.class).to(IPlaceUC.class).in(Singleton.class);
				bind(PlacelistUC.class).to(IPlacelistUC.class).in(Singleton.class);

				// Validators
				bind(AuthValidator.class).to(AuthValidator.class).in(Singleton.class);
				bind(BugReportValidator.class).to(BugReportValidator.class).in(Singleton.class);
				bind(CommentValidator.class).to(CommentValidator.class).in(Singleton.class);
				bind(ParameterValidator.class).to(ParameterValidator.class).in(Singleton.class);
				bind(PhotoValidator.class).to(PhotoValidator.class).in(Singleton.class);
				bind(PlaceValidator.class).to(PlaceValidator.class).in(Singleton.class);
				bind(PlacelistValidator.class).to(PlacelistValidator.class).in(Singleton.class);

				// Endpoints
				bind(AuthEndpoint.class).to(AuthEndpoint.class).in(Singleton.class);
				bind(BugReportEndpoint.class).to(BugReportEndpoint.class).in(Singleton.class);
				bind(PlaceEndpoint.class).to(PlaceEndpoint.class).in(Singleton.class);
				bind(PlacelistEndpoint.class).to(PlacelistEndpoint.class).in(Singleton.class);
			}
		});
	}
}
