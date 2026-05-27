package com.incidentcommander.analysis.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.beans.factory.annotation.Autowired;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

/**
 * ArchUnit architecture rules for the incident-analysis-service.
 *
 * <ul>
 *   <li>Domain layer must remain framework-independent (no Spring imports).</li>
 *   <li>All dependency injection must use constructor injection, not field injection.</li>
 * </ul>
 */
@AnalyzeClasses(
        packages = "com.incidentcommander.analysis",
        importOptions = ImportOption.DoNotIncludeTests.class
)
public class ArchitectureTest {

    @ArchTest
    static final ArchRule domainHasNoSpringDependencies = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAPackage("org.springframework..")
            .because("Domain layer must be framework-independent");

    @ArchTest
    static final ArchRule noFieldInjection = noFields()
            .that().areDeclaredInClassesThat().resideInAPackage("com.incidentcommander.analysis..")
            .should().beAnnotatedWith(Autowired.class)
            .because("Use constructor injection only — field injection hides dependencies and complicates testing");
}
