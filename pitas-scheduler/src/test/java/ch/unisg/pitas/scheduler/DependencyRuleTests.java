package ch.unisg.pitas.scheduler;

import ch.unisg.pitas.scheduler.archunit.HexagonalArchitecture;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class DependencyRuleTests {

	@Test
	void testPackageDependencies() {
		noClasses()
				.that().resideInAPackage("ch.unisg.pitas.scheduler.domain..")
				.should().dependOnClassesThat().resideInAnyPackage("ch.unisg.pitas.scheduler.application..")
				.check(new ClassFileImporter().importPackages("ch.unisg.pitas.scheduler.."));
	}

    @Test
    void validateRegistrationContextArchitecture() {
        HexagonalArchitecture.boundedContext("ch.unisg.pitas.scheduler")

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
                .importPackages("ch.unisg.pitas.scheduler"));
    }

}
