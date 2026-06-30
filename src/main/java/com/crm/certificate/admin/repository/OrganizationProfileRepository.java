package com.crm.certificate.admin.repository;

import com.crm.certificate.admin.entity.OrganizationProfileEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizationProfileRepository extends JpaRepository<OrganizationProfileEntity, Long> {

    Optional<OrganizationProfileEntity> findFirstByActiveTrueOrderByUpdatedAtDesc();

    Optional<OrganizationProfileEntity> findFirstByOrderByUpdatedAtDesc();
}
