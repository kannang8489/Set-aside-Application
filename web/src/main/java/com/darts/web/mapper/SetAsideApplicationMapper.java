package com.darts.web.mapper;

import com.darts.core.domain.SetAsideApplication;
import com.darts.web.dto.CreateApplicationRequest;
import com.darts.web.dto.SetAsideApplicationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper that converts between {@link SetAsideApplication} domain
 * entities and the web-layer DTOs.
 *
 * <p>Uses the {@link SetAsideAllocationMapper} to map nested allocations.
 * Spring-managed singleton — obtain via constructor injection.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = { SetAsideAllocationMapper.class },
        unmappedTargetPolicy = ReportingPolicy.WARN
)
public interface SetAsideApplicationMapper {

    /**
     * Maps a {@link SetAsideApplication} entity to a response DTO.
     *
     * <p>The {@code status} enum is mapped to its {@code name()} string so
     * the client receives a stable string value (e.g. {@code "DRAFT"}).
     *
     * @param entity the domain entity
     * @return the populated response DTO
     */
    @Mapping(source = "id",                   target = "id")
    @Mapping(source = "memberId",             target = "memberId")
    @Mapping(source = "institutionName",      target = "institutionName")
    @Mapping(source = "totalAmount",          target = "totalAmount")
    @Mapping(source = "setAsidePercentage",   target = "setAsidePercentage")
    @Mapping(source = "fiscalYear",           target = "fiscalYear")
    @Mapping(source = "submissionDate",       target = "submissionDate")
    @Mapping(source = "status",               target = "status")
    @Mapping(source = "notes",                target = "notes")
    @Mapping(source = "allocations",          target = "allocations")
    SetAsideApplicationDto toDto(SetAsideApplication entity);

    /**
     * Maps a list of {@link SetAsideApplication} entities to DTOs.
     *
     * @param entities the domain entity list
     * @return list of populated DTOs
     */
    List<SetAsideApplicationDto> toDtoList(List<SetAsideApplication> entities);

    /**
     * Maps a {@link CreateApplicationRequest} to a new entity.
     * Fields managed by the service (id, status, submissionDate, allocations)
     * are deliberately ignored here.
     *
     * @param request the inbound creation request
     * @return a new, non-persisted entity skeleton
     */
    @Mapping(source = "memberId",             target = "memberId")
    @Mapping(source = "institutionName",      target = "institutionName")
    @Mapping(source = "totalAmount",          target = "totalAmount")
    @Mapping(source = "setAsidePercentage",   target = "setAsidePercentage")
    @Mapping(source = "fiscalYear",           target = "fiscalYear")
    @Mapping(source = "notes",                target = "notes")
    @Mapping(target = "id",                   ignore = true)
    @Mapping(target = "status",               ignore = true)
    @Mapping(target = "submissionDate",       ignore = true)
    @Mapping(target = "allocations",          ignore = true)
    SetAsideApplication toEntity(CreateApplicationRequest request);
}
