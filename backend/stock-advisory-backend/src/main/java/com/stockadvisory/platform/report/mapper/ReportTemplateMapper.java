package com.stockadvisory.platform.report.mapper;

import com.stockadvisory.platform.report.dto.TemplateCreateRequest;
import com.stockadvisory.platform.report.dto.TemplateResponse;
import com.stockadvisory.platform.report.entity.ReportTemplate;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReportTemplateMapper {

    ReportTemplate toEntity(TemplateCreateRequest request);

    TemplateResponse toResponse(ReportTemplate template);
}