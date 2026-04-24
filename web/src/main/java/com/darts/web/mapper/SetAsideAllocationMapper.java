package com.darts.web.mapper;

import com.darts.core.domain.SetAsideAllocation;
import com.darts.web.dto.SetAsideAllocationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper that converts between {@link SetAsideAllocation} domain
 * entities and {@link SetAsideAllocationDto} transfer objects.
 *
 * <p>Spring-managed singleton — inject via constructor injection in any
 * {@code @RestController} or {@code @Service} that needs mapping.
 *
 * <p>Unmapped fields trigger a compile-time warning rather than an error
 * (e.g. the {@code application} back-reference on the entity side).
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.WARN
)
public interface SetAsideAllocationMapper {

    /**
     * Maps a single {@link SetAsideAllocation} entity to a DTO.
     *
     * @param entity the domain entity
     * @return the populated DTO
     */
    @Mapping(source = "id",                   target = "id")
    @Mapping(source = "programmeCode",        target = "programmeCode")
    @Mapping(source = "programmeName",        target = "programmeName")
    @Mapping(source = "allocatedAmount",      target = "allocatedAmount")
    @Mapping(source = "allocationPercentage", target = "allocationPercentage")
    @Mapping(source = "description",          target = "description")
    SetAsideAllocationDto toDto(SetAsideAllocation entity);

    /**
     * Maps a list of {@link SetAsideAllocation} entities to DTOs.
     *
     * @param entities the domain entity list
     * @return list of populated DTOs
     */
    List<SetAsideAllocationDto> toDtoList(List<SetAsideAllocation> entities);

    /**
     * Maps a {@link SetAsideAllocationDto} to a new entity instance.
     * The {@code application} back-reference must be set by the caller.
     *
     * @param dto the transfer object
     * @return a new, non-persisted entity
     */
    @Mapping(target = "application", ignore = true)
    SetAsideAllocation toEntity(SetAsideAllocationDto dto);
}
