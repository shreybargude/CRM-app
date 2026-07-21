package com.crm.certificate.reportcontent.repository;

import com.crm.certificate.reportcontent.entity.ReportContentBlockEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportContentBlockRepository extends JpaRepository<ReportContentBlockEntity, Long> {

    List<ReportContentBlockEntity> findByReportContentVersion_IdOrderBySequenceAscIdAsc(Long reportContentVersionId);

    boolean existsByReportContentVersion_IdAndSequenceAndIdNot(Long reportContentVersionId, Integer sequence, Long id);
}
