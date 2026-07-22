package com.crm.certificate.reportcontent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.exception.ReportContentConflictException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentBlockView;
import com.crm.certificate.reportcontent.model.ReportContentView;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class SectionCompositionServiceImplTest {

    private final SectionCompositionService service = new SectionCompositionServiceImpl();

    @Test
    void composeSectionsOrdersSectionsAndBlocksDeterministically() {
        ReportContentView laterSection = view(
            102L,
            202L,
            "LATER",
            "Later section",
            20L,
            "LATER",
            "Later section",
            20,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            "Later text",
            List.of(
                block(2L, ReportContentBlockType.PARAGRAPH, 2, "Later second", true),
                block(1L, ReportContentBlockType.PARAGRAPH, 1, "Later first", true)
            )
        );
        ReportContentView earlierSection = view(
            101L,
            201L,
            "EARLY",
            "Earlier section",
            10L,
            "EARLY",
            "Earlier section",
            10,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            "Earlier text",
            List.of(block(3L, ReportContentBlockType.PARAGRAPH, 1, "Earlier only", true))
        );

        List<ComposedReportSection> composed = service.composeSections(List.of(laterSection, earlierSection));

        assertThat(composed).extracting(ComposedReportSection::sectionCode).containsExactly("EARLY", "LATER");
        assertThat(composed.get(1).blocks()).extracting(ReportContentBlockView::sequence).containsExactly(1, 2);
    }

    @Test
    void composeSectionsSuppressesOptionalEmptySections() {
        ReportContentView optionalEmpty = view(
            103L,
            203L,
            "OPTIONAL_EMPTY",
            "Optional empty",
            30L,
            "OPTIONAL_EMPTY",
            "Optional empty",
            30,
            SectionRequirement.OPTIONAL,
            ReportRenderType.NOTE,
            "   ",
            List.of(block(4L, ReportContentBlockType.NOTE, 1, "   ", true))
        );
        ReportContentView requiredContent = view(
            104L,
            204L,
            "REQUIRED",
            "Required",
            40L,
            "REQUIRED",
            "Required",
            40,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            "Required text",
            List.of(block(5L, ReportContentBlockType.PARAGRAPH, 1, "Required text", true))
        );

        List<ComposedReportSection> composed = service.composeSections(List.of(optionalEmpty, requiredContent));

        assertThat(composed).extracting(ComposedReportSection::sectionCode).containsExactly("REQUIRED");
    }

    @Test
    void composeSectionsFailsWhenRequiredContentIsMissing() {
        ReportContentView requiredEmpty = view(
            105L,
            205L,
            "REQUIRED_EMPTY",
            "Required empty",
            50L,
            "REQUIRED_EMPTY",
            "Required empty",
            50,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            "   ",
            List.of(block(6L, ReportContentBlockType.PARAGRAPH, 1, "   ", true))
        );

        assertThatThrownBy(() -> service.composeSections(List.of(requiredEmpty)))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("Required section REQUIRED_EMPTY has no eligible content");
    }

    @Test
    void composeSectionsRejectsDuplicateSectionCodesWithDifferentDefinitions() {
        ReportContentView first = view(
            106L,
            206L,
            "DUPLICATE",
            "Duplicate",
            60L,
            "DUPLICATE",
            "Duplicate",
            60,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            "Duplicate text",
            List.of(block(7L, ReportContentBlockType.PARAGRAPH, 1, "Duplicate text", true))
        );
        ReportContentView second = view(
            107L,
            207L,
            "DUPLICATE",
            "Duplicate",
            61L,
            "DUPLICATE",
            "Duplicate",
            60,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            "Duplicate text",
            List.of(block(8L, ReportContentBlockType.PARAGRAPH, 1, "Duplicate text", true))
        );

        assertThatThrownBy(() -> service.composeSections(List.of(first, second)))
            .isInstanceOf(ReportContentConflictException.class)
            .hasMessageContaining("Duplicate report sections");
    }

    @Test
    void composeSectionsIgnoresBlankBlocksWhilePreservingRenderableContent() {
        ReportContentView content = view(
            108L,
            208L,
            "BLANK_BLOCKS",
            "Blank blocks",
            70L,
            "BLANK_BLOCKS",
            "Blank blocks",
            70,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            "Renderable text",
            List.of(
                block(9L, ReportContentBlockType.PARAGRAPH, 2, "   ", true),
                block(10L, ReportContentBlockType.PARAGRAPH, 1, "Renderable text", true)
            )
        );

        List<ComposedReportSection> composed = service.composeSections(List.of(content));

        assertThat(composed).hasSize(1);
        assertThat(composed.getFirst().blocks()).extracting(ReportContentBlockView::sequence).containsExactly(1);
    }

    private ReportContentView view(
        Long definitionId,
        Long versionId,
        String contentCode,
        String contentName,
        Long sectionId,
        String sectionCode,
        String sectionName,
        int displayOrder,
        SectionRequirement requirement,
        ReportRenderType renderType,
        String richTextContent,
        List<ReportContentBlockView> blocks
    ) {
        return new ReportContentView(
            definitionId,
            contentCode,
            contentName,
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            "HV1",
            "Hardness HV1",
            sectionId,
            sectionCode,
            sectionName,
            requirement,
            renderType,
            displayOrder,
            Boolean.TRUE,
            Boolean.TRUE,
            versionId.intValue(),
            ReportContentStatus.ACTIVE,
            ReportContentFormat.STRUCTURED,
            contentName,
            contentName + " summary",
            richTextContent,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31),
            "admin",
            "admin",
            blocks
        );
    }

    private ReportContentBlockView block(Long id, ReportContentBlockType blockType, int sequence, String textContent, boolean visible) {
        return new ReportContentBlockView(
            id,
            blockType,
            sequence,
            textContent,
            null,
            visible,
            null,
            null,
            null
        );
    }
}
