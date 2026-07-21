package com.crm.certificate.reportcontent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportBlock;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import com.crm.certificate.reportcontent.renderer.ReportSectionRenderer;
import com.crm.certificate.reportcontent.renderer.RendererRegistry;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RendererSelectionServiceImplTest {

    @Mock
    private RendererRegistry rendererRegistry;

    @Mock
    private ReportSectionRenderer renderer;

    @Test
    void renderDelegatesThroughRendererRegistry() {
        ComposedReportSection section = section(ReportRenderType.PARAGRAPH);
        RenderedReportSection rendered = rendered(ReportRenderType.PARAGRAPH);

        given(rendererRegistry.supports(ReportRenderType.PARAGRAPH)).willReturn(true);
        given(rendererRegistry.getRenderer(ReportRenderType.PARAGRAPH)).willReturn(renderer);
        given(renderer.supports(ReportRenderType.PARAGRAPH)).willReturn(true);
        given(renderer.render(section)).willReturn(rendered);

        RendererSelectionService service = service();
        RenderedReportSection output = service.render(ReportRenderType.PARAGRAPH, section);

        assertThat(output).isSameAs(rendered);
        verify(rendererRegistry).supports(ReportRenderType.PARAGRAPH);
        verify(rendererRegistry).getRenderer(ReportRenderType.PARAGRAPH);
        verify(renderer).supports(ReportRenderType.PARAGRAPH);
        verify(renderer).render(section);
    }

    @Test
    void renderRejectsUnsupportedRenderType() {
        ComposedReportSection section = section(ReportRenderType.IMAGE);

        given(rendererRegistry.supports(ReportRenderType.IMAGE)).willReturn(false);

        RendererSelectionService service = service();

        assertThatThrownBy(() -> service.render(ReportRenderType.IMAGE, section))
            .isInstanceOf(ReportContentNotFoundException.class)
            .hasMessageContaining("No renderer exists");

        verify(rendererRegistry).supports(ReportRenderType.IMAGE);
        verifyNoInteractions(renderer);
    }

    @Test
    void renderPropagatesRendererFailures() {
        ComposedReportSection section = section(ReportRenderType.PARAGRAPH);

        given(rendererRegistry.supports(ReportRenderType.PARAGRAPH)).willReturn(true);
        given(rendererRegistry.getRenderer(ReportRenderType.PARAGRAPH)).willReturn(renderer);
        given(renderer.supports(ReportRenderType.PARAGRAPH)).willReturn(true);
        given(renderer.render(any())).willThrow(new IllegalStateException("boom"));

        RendererSelectionService service = service();

        assertThatThrownBy(() -> service.render(ReportRenderType.PARAGRAPH, section))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("boom");
    }

    @Test
    void renderRejectsMismatchedSectionRenderType() {
        ComposedReportSection section = section(ReportRenderType.NOTE);

        RendererSelectionService service = service();

        assertThatThrownBy(() -> service.render(ReportRenderType.PARAGRAPH, section))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("does not match");
    }

    private RendererSelectionService service() {
        return new RendererSelectionServiceImpl(rendererRegistry);
    }

    private ComposedReportSection section(ReportRenderType renderType) {
        return new ComposedReportSection(
            1L,
            "SECTION",
            "Section",
            SectionRequirement.REQUIRED,
            renderType,
            1,
            Boolean.TRUE,
            List.of(),
            List.of()
        );
    }

    private RenderedReportSection rendered(ReportRenderType renderType) {
        return new RenderedReportSection(
            1L,
            "SECTION",
            "Section",
            SectionRequirement.REQUIRED,
            renderType,
            1,
            Boolean.TRUE,
            List.of(new RenderedReportBlock(1L, ReportContentBlockType.PARAGRAPH, 1, "value", null, true, null, null, null))
        );
    }
}
