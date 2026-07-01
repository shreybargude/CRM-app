package com.crm.certificate.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateTypeSearchRequest {
    private String typeCode;
    private String typeName;
    private int page = 0;
    private int size = 20;
    private String sortBy = "displayOrder";
    private String sortOrder = "ASC";
}
