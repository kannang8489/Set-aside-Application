package com.darts.web.controller;

import com.darts.core.domain.FundingRound;
import com.darts.core.domain.SetAsideApplication;
import com.darts.core.service.FundingRoundService;
import com.darts.metadata.dto.BaseResponseDto;
import com.darts.web.dto.FundingRoundDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for {@link FundingRound} resources.
 *
 * <p>Exposes read-only endpoints used by the frontend funding rounds screen:
 * <ul>
 *   <li>{@code GET /api/v1/funding-rounds} — list all rounds (with reservation counts)</li>
 *   <li>{@code GET /api/v1/funding-rounds/{id}} — single round with full reservation list</li>
 *   <li>{@code GET /api/v1/funding-rounds/{id}/reservations} — reservations for a round</li>
 * </ul>
 *
 * <p>All endpoints require authentication (JWT bearer token).
 */
@RestController
@RequestMapping("/api/v1/funding-rounds")
public class FundingRoundController {

    private final FundingRoundService fundingRoundService;

    public FundingRoundController(FundingRoundService fundingRoundService) {
        this.fundingRoundService = fundingRoundService;
    }

    /**
     * Returns all funding rounds ordered by fiscal year descending.
     * Each round includes its reservation count but NOT the full reservation list
     * (use the detail endpoint for that, to keep the list response lightweight).
     *
     * <p>Optionally filter by status via query param: {@code ?status=OPEN}
     *
     * @param status optional status filter (OPEN, CLOSED, UPCOMING, CANCELLED)
     * @return list of funding round DTOs
     */
    @GetMapping
    public ResponseEntity<BaseResponseDto<List<FundingRoundDto>>> getAllRounds(
            @RequestParam(required = false) String status) {

        List<FundingRound> rounds;
        if (status != null && !status.isBlank()) {
            try {
                FundingRound.Status s = FundingRound.Status.valueOf(status.toUpperCase());
                rounds = fundingRoundService.findByStatus(s);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                    .body(BaseResponseDto.fail("Invalid status value: " + status));
            }
        } else {
            rounds = fundingRoundService.findAll();
        }

        List<FundingRoundDto> dtos = rounds.stream()
            .map(r -> {
                // Load reservations count per round efficiently
                List<SetAsideApplication> apps = fundingRoundService.getReservationsForRound(r.getId());
                FundingRoundDto dto = new FundingRoundDto(r, apps.size());
                return dto;
            })
            .collect(Collectors.toList());

        return ResponseEntity.ok(BaseResponseDto.ok(dtos));
    }

    /**
     * Returns a single funding round with its full reservation list.
     * All reservation fields (ID, institution name, amount, contact person) are included.
     *
     * @param id the funding round primary key
     * @return the funding round DTO with nested reservations
     */
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDto<FundingRoundDto>> getRoundById(@PathVariable Long id) {
        return fundingRoundService.findByIdWithApplications(id)
            .map(round -> ResponseEntity.ok(BaseResponseDto.ok(new FundingRoundDto(round))))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Returns only the reservations (applications) that belong to the given funding round.
     * Useful for lazy-loading the reservation table when a round is expanded.
     *
     * @param id the funding round primary key
     * @return list of reservation summary DTOs
     */
    @GetMapping("/{id}/reservations")
    public ResponseEntity<BaseResponseDto<List<FundingRoundDto.ReservationSummaryDto>>> getReservationsForRound(
            @PathVariable Long id) {

        List<SetAsideApplication> apps = fundingRoundService.getReservationsForRound(id);
        List<FundingRoundDto.ReservationSummaryDto> dtos = apps.stream()
            .map(FundingRoundDto.ReservationSummaryDto::new)
            .collect(Collectors.toList());

        return ResponseEntity.ok(BaseResponseDto.ok(dtos));
    }
}
