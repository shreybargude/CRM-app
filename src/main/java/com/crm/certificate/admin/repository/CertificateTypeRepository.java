package com.crm.certificate.admin.repository;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CertificateTypeRepository extends JpaRepository<CertificateTypeEntity, Long>, JpaSpecificationExecutor<CertificateTypeEntity> {

    Optional<CertificateTypeEntity> findByTypeCodeIgnoreCase(String typeCode);

    boolean existsByTypeCodeIgnoreCase(String typeCode);

    boolean existsByTypeCodeIgnoreCaseAndIdNot(String typeCode, Long id);

    boolean existsByDisplayOrder(Integer displayOrder);

    boolean existsByDisplayOrderAndIdNot(Integer displayOrder, Long id);

    Page<CertificateTypeEntity> findAllByOrderByDisplayOrderAscTypeCodeAsc(Pageable pageable);

    List<CertificateTypeEntity> findAllByOrderByDisplayOrderAscTypeCodeAsc();
}
