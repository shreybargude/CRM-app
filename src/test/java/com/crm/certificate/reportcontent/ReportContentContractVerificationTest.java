package com.crm.certificate.reportcontent;

import static org.assertj.core.api.Assertions.assertThat;

import com.crm.certificate.reportcontent.controller.ReportContentDashboardController;
import com.crm.certificate.reportcontent.renderer.RendererRegistryImpl;
import com.crm.certificate.reportcontent.service.RendererSelectionServiceImpl;
import com.crm.certificate.reportcontent.service.ReportContentAdministrationServiceImpl;
import com.crm.certificate.reportcontent.service.ReportContentDashboardServiceImpl;
import com.crm.certificate.reportcontent.service.ReportContentResolutionServiceImpl;
import com.crm.certificate.reportcontent.service.SectionCompositionServiceImpl;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

class ReportContentContractVerificationTest {

    @Test
    void reportContentClassesRemainInsideApprovedPackages() {
        assertThat(ReportContentDashboardController.class.getPackageName()).isEqualTo("com.crm.certificate.reportcontent.controller");
        assertThat(ReportContentDashboardServiceImpl.class.getPackageName()).isEqualTo("com.crm.certificate.reportcontent.service");
        assertThat(ReportContentAdministrationServiceImpl.class.getPackageName()).isEqualTo("com.crm.certificate.reportcontent.service");
        assertThat(ReportContentResolutionServiceImpl.class.getPackageName()).isEqualTo("com.crm.certificate.reportcontent.service");
        assertThat(SectionCompositionServiceImpl.class.getPackageName()).isEqualTo("com.crm.certificate.reportcontent.service");
        assertThat(RendererSelectionServiceImpl.class.getPackageName()).isEqualTo("com.crm.certificate.reportcontent.service");
        assertThat(RendererRegistryImpl.class.getPackageName()).isEqualTo("com.crm.certificate.reportcontent.renderer");
    }

    @Test
    void dashboardControllerMappingsMatchTheApprovedAdminContract() {
        RequestMapping classMapping = ReportContentDashboardController.class.getAnnotation(RequestMapping.class);
        assertThat(classMapping).isNotNull();
        assertThat(classMapping.value()).containsExactly("/admin/report-content");

        assertGetMapping("dashboard", "", "/");
        assertGetMapping("create", "/create");
        assertGetMapping("view", "/{id}");
        assertGetMapping("edit", "/{id}/edit");
        assertGetMapping("preview", "/{id}/preview");
        assertGetMapping("history", "/{id}/versions");
        assertPostMapping("save");
        assertPostMapping("update", "/{id}");
        assertPostMapping("previewSubmit", "/{id}/preview");
        assertPostMapping("activate", "/{id}/activate");
        assertPostMapping("deactivate", "/{id}/deactivate");
        assertPostMapping("reorder", "/reorder");
    }

    @Test
    void runtimeServiceContractsExposeExpectedMethods() {
        assertThat(methodNames(ReportContentResolutionServiceImpl.class))
            .contains("resolveContent", "resolveActiveContent", "resolvePreviewContent");
        assertThat(methodNames(SectionCompositionServiceImpl.class))
            .contains("composeSections", "suppressEmptyOptionalSections");
        assertThat(methodNames(RendererRegistryImpl.class))
            .contains("register", "getRenderer", "supports");
        assertThat(methodNames(RendererSelectionServiceImpl.class))
            .contains("selectRenderer", "render");
    }

    private void assertGetMapping(String methodName, String... expectedPaths) {
        Method method = findMethod(methodName);
        GetMapping mapping = method.getAnnotation(GetMapping.class);
        assertThat(mapping).isNotNull();
        assertThat(mapping.value()).containsExactly(expectedPaths);
    }

    private void assertPostMapping(String methodName, String... expectedPaths) {
        Method method = findMethod(methodName);
        PostMapping mapping = method.getAnnotation(PostMapping.class);
        assertThat(mapping).isNotNull();
        assertThat(mapping.value()).containsExactly(expectedPaths);
    }

    private Method findMethod(String methodName) {
        return Arrays.stream(ReportContentDashboardController.class.getDeclaredMethods())
            .filter(method -> method.getName().equals(methodName))
            .findFirst()
            .orElseThrow(() -> new AssertionError("Missing controller method " + methodName));
    }

    private Set<String> methodNames(Class<?> type) {
        return Arrays.stream(type.getDeclaredMethods())
            .map(Method::getName)
            .collect(Collectors.toSet());
    }
}
