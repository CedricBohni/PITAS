package ch.unisg.pitas.jobs;

import ch.unisg.pitas.jobs.archunit.HexagonalArchitecture;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class DependencyRuleTests {

	@Test
	void testPackageDependencies() {
		noClasses()
				.that()
				.resideInAPackage("ch.unisg.pitas.jobs.domain..")
				.should()
				.dependOnClassesThat()
				.resideInAnyPackage("ch.unisg.pitas.jobs.application..")
				.check(new ClassFileImporter()
						.importPackages("ch.unisg.pitas.jobs.."));
	}

    @Test
    void validateRegistrationContextArchitecture() {
        HexagonalArchitecture.boundedContext("ch.unisg.pitas.jobs")

            .withDomainLayer("domain")

            .withAdaptersLayer("adapter")
            .incoming("in.web")
            .outgoing("out.persistence")
            .and()

            .withApplicationLayer("application")
            .incomingPorts("port.in")
            .outgoingPorts("port.out")
            .and()
            .check(new ClassFileImporter()
                .importPackages("ch.unisg.pitas.jobs"));
    }

}
