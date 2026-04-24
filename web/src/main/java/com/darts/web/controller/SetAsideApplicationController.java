package com.darts.web.controller;

import com.darts.core.domain.SetAsideAllocation;
import com.darts.core.domain.SetAsideApplication;
import com.darts.core.service.SetAsideApplicationService;
import com.darts.metadata.dto.BaseResponseDto;
import com.darts.web.dto.CreateApplicationRequest;
import com.darts.web.dto.SetAsideAllocationDto;
import com.darts.web.dto.SetAsideApplicationDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/set-aside-applications")
public class SetAsideApplicationController {

    private final SetAsideApplicationService applicationService;

    public SetAsideApplicationController(SetAsideApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<BaseResponseDto<SetAsideApplicationDto>> create(@RequestBody CreateApplicationRequest request) {
        // Validate that memberId from request matches the authenticated user
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        if (!currentUsername.equals(request.getMemberId())) {
            throw new com.darts.metadata.exception.ValidationException(
                "Member ID mismatch",
                com.darts.metadata.constants.ErrorCodes.ACCESS_DENIED,
                java.util.Collections.singletonList(
                    new com.darts.metadata.exception.ValidationException.FieldError("memberId", request.getMemberId(), "does not match authenticated user")
                )
            );
        }

        SetAsideApplication entity = applicationService.createApplication(
                request.getMemberId(),
                request.getInstitutionName(),
                request.getTotalAmount(),
                request.getSetAsidePercentage(),
                request.getFiscalYear(),
                request.getNotes(),
                request.getFundingRoundId(),
                request.getProjectName()
        );
        return ResponseEntity.ok(BaseResponseDto.ok(new SetAsideApplicationDto(entity), "Application created successfully."));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDto<SetAsideApplicationDto>> getById(@PathVariable Long id) {
        // Validate that application belongs to the authenticated user
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        
        return applicationService.findByIdWithAllocations(id)
                .map(entity -> {
                    if (!currentUsername.equals(entity.getMemberId())) {
                        return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).<BaseResponseDto<SetAsideApplicationDto>>build();
                    }
                    return ResponseEntity.ok(BaseResponseDto.ok(new SetAsideApplicationDto(entity)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<BaseResponseDto<List<SetAsideApplicationDto>>> getByMember(@PathVariable String memberId) {
        // Validate that memberId matches the authenticated user
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        if (!currentUsername.equals(memberId)) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).build();
        }

        List<SetAsideApplicationDto> list = applicationService.findByMemberId(memberId).stream()
                .map(SetAsideApplicationDto::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(BaseResponseDto.ok(list));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponseDto<SetAsideApplicationDto>> update(@PathVariable Long id, @RequestBody CreateApplicationRequest request) {
        // Validate that memberId from request matches the authenticated user
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        if (!currentUsername.equals(request.getMemberId())) {
            throw new com.darts.metadata.exception.ValidationException(
                "Member ID mismatch",
                com.darts.metadata.constants.ErrorCodes.ACCESS_DENIED,
                java.util.Collections.singletonList(
                    new com.darts.metadata.exception.ValidationException.FieldError("memberId", request.getMemberId(), "does not match authenticated user")
                )
            );
        }

        SetAsideApplication entity = applicationService.updateApplication(
                id,
                request.getInstitutionName(),
                request.getTotalAmount(),
                request.getSetAsidePercentage(),
                request.getFiscalYear(),
                request.getNotes()
        );
        return ResponseEntity.ok(BaseResponseDto.ok(new SetAsideApplicationDto(entity), "Application updated successfully."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponseDto<Void>> delete(@PathVariable Long id) {
        // Validate that application belongs to the authenticated user
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        SetAsideApplication app = applicationService.findById(id)
                .orElseThrow(() -> new com.darts.metadata.exception.ResourceNotFoundException("SetAsideApplication", id));
        
        if (!currentUsername.equals(app.getMemberId())) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).build();
        }

        applicationService.deleteApplication(id);
        return ResponseEntity.ok(BaseResponseDto.ok(null, "Application deleted successfully."));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<BaseResponseDto<SetAsideApplicationDto>> submit(@PathVariable Long id) {
        // Validate that application belongs to the authenticated user
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        SetAsideApplication app = applicationService.findById(id)
                .orElseThrow(() -> new com.darts.metadata.exception.ResourceNotFoundException("SetAsideApplication", id));
        
        if (!currentUsername.equals(app.getMemberId())) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).build();
        }

        // Guard: ensure at least one allocation exists before submission
        if (app.getAllocations().isEmpty()) {
             // Attempt to auto-repair by adding default allocation if it's a set-aside app
             applicationService.addAllocation(id, "SET-ASIDE", "Set-Aside General Allocation", app.getTotalAmount(), java.math.BigDecimal.valueOf(100), "Auto-generated");
        }

        SetAsideApplication entity = applicationService.submitApplication(id, LocalDate.now());
        return ResponseEntity.ok(BaseResponseDto.ok(new SetAsideApplicationDto(entity), "Application submitted successfully."));
    }

    @PostMapping("/{id}/allocations")
    public ResponseEntity<BaseResponseDto<SetAsideApplicationDto>> addAllocation(
            @PathVariable Long id, @RequestBody SetAsideAllocationDto allocationDto) {
        // Validate that application belongs to the authenticated user
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        SetAsideApplication app = applicationService.findById(id)
                .orElseThrow(() -> new com.darts.metadata.exception.ResourceNotFoundException("SetAsideApplication", id));
        
        if (!currentUsername.equals(app.getMemberId())) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).build();
        }

        SetAsideApplication entity = applicationService.addAllocation(
                id,
                allocationDto.getProgrammeCode(),
                allocationDto.getProgrammeName(),
                allocationDto.getAllocatedAmount(),
                allocationDto.getAllocationPercentage(),
                allocationDto.getDescription()
        );
        return ResponseEntity.ok(BaseResponseDto.ok(new SetAsideApplicationDto(entity), "Allocation added successfully."));
    }

    @DeleteMapping("/{id}/allocations/{allocationId}")
    public ResponseEntity<BaseResponseDto<SetAsideApplicationDto>> removeAllocation(
            @PathVariable Long id, @PathVariable Long allocationId) {
        // Validate that application belongs to the authenticated user
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        SetAsideApplication app = applicationService.findById(id)
                .orElseThrow(() -> new com.darts.metadata.exception.ResourceNotFoundException("SetAsideApplication", id));
        
        if (!currentUsername.equals(app.getMemberId())) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).build();
        }

        SetAsideApplication entity = applicationService.removeAllocation(id, allocationId);
        return ResponseEntity.ok(BaseResponseDto.ok(new SetAsideApplicationDto(entity), "Allocation removed successfully."));
    }
}
