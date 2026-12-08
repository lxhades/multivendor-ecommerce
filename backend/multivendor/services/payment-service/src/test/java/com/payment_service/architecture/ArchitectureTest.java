package com.payment_service.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.library.GeneralCodingRules;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Kiem tra dependency rule cua Clean Architecture / Hexagonal cho order_service.
 *
 * <pre>
 *   adapter.in  ──►  application  ──►  domain
 *   adapter.out ──►  application  ──►  domain      (adapter implement port cua application/domain)
 * </pre>
 *
 * Tat ca rule la strict (khong co no ky thuat). Khi gap vi pham cu can xu ly dan,
 * boc rule bang FreezingArchRule.freeze(...) (xem archunit.properties) va ghi vao CLAUDE.md,
 * khong duoc noi long rule de "cho qua".
 */
class ArchitectureTest {

    private static final String DOMAIN = "com.payment_service.domain..";
    private static final String APPLICATION = "com.payment_service.application..";
    private static final String ADAPTER_IN = "com.payment_service.adapter.in..";
    private static final String ADAPTER_OUT = "com.payment_service.adapter.out..";
    private static final String ADAPTER = "com.payment_service.adapter..";

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.payment_service");
    }

    // ---------- STRICT ----------

    @Test
    void domain_does_not_depend_on_application_or_adapters() {
        noClasses().that().resideInAPackage(DOMAIN)
                .should().dependOnClassesThat().resideInAnyPackage(APPLICATION, ADAPTER)
                .because("domain la lop trong cung, khong duoc biet lop ngoai")
                .check(classes);
    }

    @Test
    void domain_is_framework_free() {
        // Giong order_service: cho phep Page/Pageable (payment-service hien khong dung).
        DescribedPredicate<JavaClass> frameworkExceptPaging =
                JavaClass.Predicates.resideInAnyPackage(
                                "org.springframework..", "jakarta..", "lombok..", "com.fasterxml..")
                        .and(JavaClass.Predicates.resideOutsideOfPackages("org.springframework.data.domain.."));

        noClasses().that().resideInAPackage(DOMAIN)
                .should().dependOnClassesThat(frameworkExceptPaging)
                .because("domain la Java thuan: khong Spring, JPA, Jackson")
                .check(classes);
    }

    @Test
    void inbound_adapters_do_not_depend_on_outbound_adapters() {
        noClasses().that().resideInAPackage(ADAPTER_IN)
                .should().dependOnClassesThat().resideInAPackage(ADAPTER_OUT)
                .because("controller/consumer phai di qua use case (application), khong goi thang adapter.out")
                .check(classes);
    }

    @Test
    void no_dependency_on_other_services() {
        noClasses().that().resideInAPackage("com.payment_service..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.auth_service..", "com.product_service..", "com.inventory_service..", "com.order_service..",
                        "com.shipping_service..", "com.chatservice..")
                .because("service chi giao tiep qua HTTP port hoac event Kafka, khong chia se code")
                .check(classes);
    }

    @Test
    void application_does_not_depend_on_adapters() {
        noClasses().that().resideInAPackage(APPLICATION)
                .should().dependOnClassesThat().resideInAPackage(ADAPTER)
                .because("application chi phu thuoc port; adapter implement port")
                .check(classes);
    }

    @Test
    void application_is_free_of_persistence_and_web_details() {
        // @Service/@Transactional duoc chap nhan; JPA, Spring Data JPA va HTTP/web thi khong.
        // Use case nem DomainException (com.common) hoac exception nghiep vu rieng; adapter.in map sang HTTP.
        noClasses().that().resideInAPackage(APPLICATION)
                .should().dependOnClassesThat().resideInAnyPackage(
                        "jakarta.persistence..", "org.springframework.data.jpa..",
                        "org.springframework.http..", "org.springframework.web..",
                        "org.springframework.dao..")
                .because("use case nem exception nghiep vu, adapter.in map sang HTTP status")
                .check(classes);
    }

    @Test
    void outbound_adapters_do_not_depend_on_inbound_adapters() {
        noClasses().that().resideInAPackage(ADAPTER_OUT)
                .should().dependOnClassesThat().resideInAPackage(ADAPTER_IN)
                .check(classes);
    }

    @Test
    void ports_and_repositories_are_interfaces() {
        // Record/class long ben trong interface port (vd. VerifiedVariant) la DTO, khong tinh.
        classes().that().resideInAnyPackage("..application..port..", "com.payment_service.domain.repository..")
                .and().areTopLevelClasses()
                .should().beInterfaces()
                .check(classes);
    }

    @Test
    void no_field_injection() {
        GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION.check(classes);
    }
}
