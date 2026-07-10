package com.crm.certificate;

import static org.assertj.core.api.Assertions.assertThat;

import com.crm.certificate.admin.controller.AccreditationController;
import com.crm.certificate.admin.controller.AdminDashboardController;
import com.crm.certificate.admin.controller.BrandingAssetController;
import com.crm.certificate.admin.controller.CertificateTypeController;
import com.crm.certificate.admin.controller.OrganizationProfileController;
import com.crm.certificate.admin.controller.ReportSectionController;
import com.crm.certificate.admin.controller.SignatoryController;
import com.crm.certificate.admin.controller.StandardsController;
import com.crm.certificate.admin.controller.TemplateController;
import com.crm.certificate.admin.controller.WatermarkController;
import com.crm.certificate.admin.service.AccreditationProfileServiceImpl;
import com.crm.certificate.admin.service.AdminDashboardServiceImpl;
import com.crm.certificate.admin.service.BrandingAssetServiceImpl;
import com.crm.certificate.admin.service.CertificateTypeServiceImpl;
import com.crm.certificate.admin.service.OrganizationProfileServiceImpl;
import com.crm.certificate.admin.service.ReportSectionDefinitionServiceImpl;
import com.crm.certificate.admin.service.SignatoryProfileServiceImpl;
import com.crm.certificate.admin.service.StandardReferenceServiceImpl;
import com.crm.certificate.admin.service.TemplateServiceImpl;
import com.crm.certificate.admin.service.WatermarkProfileServiceImpl;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.jupiter.api.Test;

class AdminArchitectureVerificationTest {

    @Test
    void adminPackagesFollowApprovedArchitecture() {
        List<Class<?>> controllers = List.of(
            AdminDashboardController.class,
            OrganizationProfileController.class,
            BrandingAssetController.class,
            CertificateTypeController.class,
            TemplateController.class,
            StandardsController.class,
            SignatoryController.class,
            AccreditationController.class,
            ReportSectionController.class,
            WatermarkController.class
        );
        for (Class<?> controller : controllers) {
            assertThat(controller.getPackageName()).isEqualTo("com.crm.certificate.admin.controller");
        }

        List<Class<?>> services = List.of(
            AdminDashboardServiceImpl.class,
            OrganizationProfileServiceImpl.class,
            BrandingAssetServiceImpl.class,
            CertificateTypeServiceImpl.class,
            TemplateServiceImpl.class,
            StandardReferenceServiceImpl.class,
            SignatoryProfileServiceImpl.class,
            AccreditationProfileServiceImpl.class,
            ReportSectionDefinitionServiceImpl.class,
            WatermarkProfileServiceImpl.class
        );
        for (Class<?> service : services) {
            assertThat(service.getPackageName()).isEqualTo("com.crm.certificate.admin.service");
        }
    }

    @Test
    void controllersUseExpectedServiceInjectionBoundaries() {
        assertThat(hasFieldType(AdminDashboardController.class, "adminDashboardService", "com.crm.certificate.admin.service.AdminDashboardService")).isTrue();
        assertThat(hasFieldType(TemplateController.class, "templateService", "com.crm.certificate.admin.service.TemplateService")).isTrue();
        assertThat(hasFieldType(ReportSectionController.class, "service", "com.crm.certificate.admin.service.ReportSectionDefinitionService")).isTrue();
        assertThat(hasFieldType(SignatoryController.class, "service", "com.crm.certificate.admin.service.SignatoryProfileService")).isTrue();
        assertThat(hasFieldType(AccreditationController.class, "service", "com.crm.certificate.admin.service.AccreditationProfileService")).isTrue();
    }

    private boolean hasFieldType(Class<?> type, String fieldName, String expectedTypeName) {
        try {
            Field field = type.getDeclaredField(fieldName);
            return field.getType().getName().equals(expectedTypeName);
        } catch (NoSuchFieldException ex) {
            return false;
        }
    }
}
