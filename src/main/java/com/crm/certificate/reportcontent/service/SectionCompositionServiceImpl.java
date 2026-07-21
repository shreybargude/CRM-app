package com.crm.certificate.reportcontent.service;

import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.exception.ReportContentConflictException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentBlockView;
import com.crm.certificate.reportcontent.model.ReportContentView;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class SectionCompositionServiceImpl implements SectionCompositionService {

    @Override
    public List<ComposedReportSection> composeSections(List<ReportContentView> resolvedContentViews) {
        if (resolvedContentViews == null) {
            throw new ReportContentValidationException("Resolved report content is required.");
        }
        Map<String, List<ReportContentView>> bySectionCode = resolvedContentViews.stream()
            .filter(Objects::nonNull)
            .sorted(contentOrdering())
            .collect(Collectors.groupingBy(ReportContentView::sectionCode, LinkedHashMap::new, Collectors.toList()));

        List<ComposedReportSection> composedSections = new ArrayList<>();
        for (Map.Entry<String, List<ReportContentView>> entry : bySectionCode.entrySet()) {
            List<ReportContentView> sectionViews = entry.getValue();
            ReportContentView representative = sectionViews.get(0);
            validateSectionConsistency(sectionViews, representative);

            List<ReportContentBlockView> resolvedBlocks = sectionViews.stream()
                .flatMap(view -> view.blocks().stream())
                .filter(ReportContentBlockView::isRenderable)
                .sorted(blockOrdering())
                .toList();

            boolean hasRenderableContent = sectionViews.stream().anyMatch(ReportContentView::hasRenderableContent) || !resolvedBlocks.isEmpty();
            if (!hasRenderableContent) {
                if (representative.sectionRequirement() == SectionRequirement.REQUIRED) {
                    throw new ReportContentValidationException("Required section " + representative.sectionCode() + " has no eligible content.");
                }
                if (representative.sectionRequirement() == SectionRequirement.OPTIONAL) {
                    continue;
                }
            }

            composedSections.add(new ComposedReportSection(
                representative.reportSectionId(),
                representative.sectionCode(),
                representative.sectionName(),
                representative.sectionRequirement(),
                representative.renderType(),
                representative.displayOrder(),
                representative.visible(),
                List.copyOf(sectionViews),
                resolvedBlocks
            ));
        }

        return List.copyOf(composedSections);
    }

    @Override
    public List<ComposedReportSection> suppressEmptyOptionalSections(List<ComposedReportSection> composedSections) {
        if (composedSections == null) {
            throw new ReportContentValidationException("Composed report sections are required.");
        }
        return composedSections.stream()
            .filter(Objects::nonNull)
            .filter(section -> section.sectionRequirement() != SectionRequirement.OPTIONAL || section.isRenderable())
            .toList();
    }

    private void validateSectionConsistency(List<ReportContentView> sectionViews, ReportContentView representative) {
        long distinctSectionIds = sectionViews.stream().map(ReportContentView::reportSectionId).distinct().count();
        if (distinctSectionIds > 1) {
            throw new ReportContentConflictException("Duplicate report sections were found for section code " + representative.sectionCode() + ".");
        }
        long distinctDefinitions = sectionViews.stream().map(ReportContentView::definitionId).distinct().count();
        if (distinctDefinitions != sectionViews.size()) {
            throw new ReportContentConflictException("Duplicate report content definitions were found for section code " + representative.sectionCode() + ".");
        }
        for (ReportContentView view : sectionViews) {
            if (!Objects.equals(view.sectionName(), representative.sectionName())
                || !Objects.equals(view.sectionRequirement(), representative.sectionRequirement())
                || !Objects.equals(view.renderType(), representative.renderType())
                || !Objects.equals(view.displayOrder(), representative.displayOrder())) {
                throw new ReportContentConflictException("Conflicting metadata was found for report section " + representative.sectionCode() + ".");
            }
        }
    }

    private Comparator<ReportContentView> contentOrdering() {
        return Comparator
            .comparing(ReportContentView::displayOrder, Comparator.nullsLast(Integer::compareTo))
            .thenComparing(ReportContentView::sectionCode, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
            .thenComparing(ReportContentView::versionNumber, Comparator.nullsLast(Integer::compareTo))
            .thenComparing(ReportContentView::definitionId, Comparator.nullsLast(Long::compareTo));
    }

    private Comparator<ReportContentBlockView> blockOrdering() {
        return Comparator
            .comparing(ReportContentBlockView::sequence, Comparator.nullsLast(Integer::compareTo))
            .thenComparing(ReportContentBlockView::id, Comparator.nullsLast(Long::compareTo));
    }
}
