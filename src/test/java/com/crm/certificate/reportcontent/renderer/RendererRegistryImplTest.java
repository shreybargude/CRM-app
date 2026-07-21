package com.crm.certificate.reportcontent.renderer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.exception.ReportContentConflictException;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentBlockView;
import com.crm.certificate.reportcontent.model.RenderedReportBlock;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import java.util.List;
import org.junit.jupiter.api.Test;

class RendererRegistryImplTest {

    @Test
    void registrySupportsAllApprovedRenderTypes() {
        RendererRegistryImpl registry = registry();

        assertThat(registry.supports(ReportRenderType.PARAGRAPH)).isTrue();
        assertThat(registry.supports(ReportRenderType.BULLET_LIST)).isTrue();
        assertThat(registry.supports(ReportRenderType.NUMBERED_LIST)).isTrue();
        assertThat(registry.supports(ReportRenderType.NOTE)).isTrue();
        assertThat(registry.supports(ReportRenderType.TECHNICAL_SPECIFICATIONS)).isTrue();
        assertThat(registry.supports(ReportRenderType.REPEATABILITY_TABLE)).isTrue();
        assertThat(registry.supports(ReportRenderType.VERIFICATION)).isTrue();
        assertThat(registry.supports(ReportRenderType.SIGNATORY)).isTrue();
        assertThat(registry.supports(ReportRenderType.IMAGE)).isTrue();
        assertThat(registry.supports(ReportRenderType.FOOTER)).isTrue();

        assertThat(registry.getRenderer(ReportRenderType.PARAGRAPH)).isInstanceOf(ParagraphRenderer.class);
        assertThat(registry.getRenderer(ReportRenderType.BULLET_LIST)).isInstanceOf(BulletRenderer.class);
        assertThat(registry.getRenderer(ReportRenderType.NUMBERED_LIST)).isInstanceOf(NumberedListRenderer.class);
        assertThat(registry.getRenderer(ReportRenderType.NOTE)).isInstanceOf(NoteRenderer.class);
        assertThat(registry.getRenderer(ReportRenderType.TECHNICAL_SPECIFICATIONS)).isInstanceOf(TechnicalSpecificationRenderer.class);
        assertThat(registry.getRenderer(ReportRenderType.REPEATABILITY_TABLE)).isInstanceOf(RepeatabilityRenderer.class);
        assertThat(registry.getRenderer(ReportRenderType.VERIFICATION)).isInstanceOf(VerificationRenderer.class);
        assertThat(registry.getRenderer(ReportRenderType.SIGNATORY)).isInstanceOf(SignatoryRenderer.class);
        assertThat(registry.getRenderer(ReportRenderType.IMAGE)).isInstanceOf(ImageRenderer.class);
        assertThat(registry.getRenderer(ReportRenderType.FOOTER)).isInstanceOf(FooterRenderer.class);
    }

    @Test
    void registryRejectsDuplicateRegistration() {
        RendererRegistryImpl registry = new RendererRegistryImpl(List.of(new ParagraphRenderer()));

        assertThatThrownBy(() -> registry.register(ReportRenderType.PARAGRAPH, new ParagraphRenderer()))
            .isInstanceOf(ReportContentConflictException.class)
            .hasMessageContaining("already registered");
    }

    @Test
    void registryFailsWhenRendererIsMissing() {
        RendererRegistryImpl registry = new RendererRegistryImpl(List.of(new ParagraphRenderer()));

        assertThatThrownBy(() -> registry.getRenderer(ReportRenderType.IMAGE))
            .isInstanceOf(ReportContentNotFoundException.class)
            .hasMessageContaining("No renderer registered");
    }

    @Test
    void paragraphRendererProducesPresentationOutputOnly() {
        ParagraphRenderer renderer = new ParagraphRenderer();
        ComposedReportSection section = section(ReportRenderType.PARAGRAPH, List.of(
            block(1L, ReportContentBlockType.PARAGRAPH, 2, "Second", true),
            block(2L, ReportContentBlockType.PARAGRAPH, 1, "First", true)
        ));

        RenderedReportSection rendered = renderer.render(section);

        assertThat(rendered.sectionCode()).isEqualTo("SECTION");
        assertThat(rendered.renderType()).isEqualTo(ReportRenderType.PARAGRAPH);
        assertThat(rendered.blocks()).hasSize(2);
        assertThat(rendered.blocks()).extracting(RenderedReportBlock::sequence).containsExactly(1, 2);
    }

    private RendererRegistryImpl registry() {
        return new RendererRegistryImpl(List.of(
            new ParagraphRenderer(),
            new BulletRenderer(),
            new NumberedListRenderer(),
            new NoteRenderer(),
            new TechnicalSpecificationRenderer(),
            new RepeatabilityRenderer(),
            new VerificationRenderer(),
            new SignatoryRenderer(),
            new ImageRenderer(),
            new FooterRenderer()
        ));
    }

    private ComposedReportSection section(ReportRenderType renderType, List<ReportContentBlockView> blocks) {
        return new ComposedReportSection(
            1L,
            "SECTION",
            "Section",
            SectionRequirement.REQUIRED,
            renderType,
            1,
            Boolean.TRUE,
            List.of(),
            blocks
        );
    }

    private ReportContentBlockView block(Long id, ReportContentBlockType blockType, int sequence, String textContent, boolean visible) {
        return new ReportContentBlockView(id, blockType, sequence, textContent, null, visible, null, null, null);
    }
}
