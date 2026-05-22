package ch.unisg.pitas.workerpool;

import ch.unisg.pitas.workerpool.archunit.HexagonalArchitecture;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class DependencyRuleTests {

    @Test
    void domainModelDoesNotDependOnApplication() {
        noClasses()
            .that().resideInAPackage("ch.unisg.pitas.workerpool.domain..")
            .should().dependOnClassesThat().resideInAnyPackage("ch.unisg.pitas.workerpool.application..")
            .check(new ClassFileImporter().importPackages("ch.unisg.pitas.workerpool.."));
    }

    @Test
    void validateRegistrationContextArchitecture() {
        HexagonalArchitecture.boundedContext("ch.unisg.pitas.workerpool")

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
                .importPackages("ch.unisg.pitas.workerpool"));
    }

}
