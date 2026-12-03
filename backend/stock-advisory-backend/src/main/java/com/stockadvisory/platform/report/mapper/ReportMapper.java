package com.stockadvisory.platform.report.mapper;

import com.stockadvisory.platform.report.dto.ReportCreateRequest;
import com.stockadvisory.platform.report.dto.ReportResponse;
import com.stockadvisory.platform.report.entity.Report;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReportMapper {

    @Mapping(target = "reportId", ignore = true)
    @Mapping(target = "advisor", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Report toEntity(ReportCreateRequest request);

    // MapStruct will automatically map same-name fields
    ReportResponse toResponse(Report report);
}