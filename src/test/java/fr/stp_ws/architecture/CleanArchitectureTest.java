package fr.stp_ws.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Clean architecture tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@AnalyzeClasses(packages = "fr.stp_ws", importOptions = ImportOption.DoNotIncludeTests.class)
class CleanArchitectureTest {

	/**
	 * Application layer must not depend on data adapters or presentation
	 *
	 * Exception: ..data.model.. is an explicit shared kernel between application
	 * and data because entities cross port signatures by design
	 */
	@ArchTest
	static final ArchRule application_must_not_depend_on_data_or_presentation = noClasses().that()
			.resideInAPackage("..application..").should().dependOnClassesThat()
			.resideInAnyPackage("..data.repository..", "..data.service..", "..data.security..", "..data.config..",
					"..presentation..");

	/**
	 * Presentation layer must not depend on data or config
	 */
	@ArchTest
	static final ArchRule presentation_must_not_depend_on_data_or_config = noClasses().that()
			.resideInAPackage("..presentation..").should().dependOnClassesThat()
			.resideInAnyPackage("..data..", "..config..");

	/**
	 * Presentation must only reach application through inbound ports and security
	 * port (not use case impl, services, mappers or outbound repository ports)
	 */
	@ArchTest
	static final ArchRule presentation_must_not_depend_on_application_internals = noClasses().that()
			.resideInAPackage("..presentation..").should().dependOnClassesThat()
			.resideInAnyPackage("..application.usecase.impl..", "..application.service..", "..application.mapper..",
					"..application.repository..", "..application.config..");

	/**
	 * Data adapters must not depend on presentation
	 */
	@ArchTest
	static final ArchRule data_must_not_depend_on_presentation = noClasses().that().resideInAPackage("..data..")
			.should().dependOnClassesThat().resideInAnyPackage("..presentation..");

	/**
	 * Data adapters must only depend on application outbound ports (not use cases,
	 * services or mappers)
	 */
	@ArchTest
	static final ArchRule data_must_not_depend_on_application_internals = noClasses().that()
			.resideInAPackage("..data..").should().dependOnClassesThat()
			.resideInAnyPackage("..application.usecase..", "..application.service..", "..application.mapper..");

	/**
	 * Domain layer should not depend on other layers
	 */
	@ArchTest
	static final ArchRule domain_must_not_depend_on_other_layers = noClasses().that().resideInAPackage("..domain..")
			.should().dependOnClassesThat()
			.resideInAnyPackage("..application..", "..data..", "..presentation..", "..config..");

	/**
	 * Domain layer should not depend on frameworks
	 */
	@ArchTest
	static final ArchRule domain_must_not_depend_on_frameworks = noClasses().that().resideInAPackage("..domain..")
			.should().dependOnClassesThat()
			.resideInAnyPackage("jakarta..", "org.hibernate..", "io.jsonwebtoken..", "org.glassfish.jersey..");
}
