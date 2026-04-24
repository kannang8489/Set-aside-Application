package com.darts.core.service.impl;

import com.darts.core.domain.FundingRound;
import com.darts.core.domain.SetAsideApplication;
import com.darts.core.repository.FundingRoundRepository;
import com.darts.core.repository.SetAsideApplicationRepository;
import com.darts.core.service.FundingRoundService;
import com.darts.metadata.exception.ResourceNotFoundException;
import com.darts.metadata.exception.ValidationException;
import com.darts.metadata.constants.ErrorCodes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Concrete implementation of {@link FundingRoundService}.
 *
 * <p>Handles all lifecycle operations on {@link FundingRound} aggregates.
 * All mutating methods are wrapped in transactions; read-only methods use
 * {@code readOnly=true} for performance.
 */
@Service
@Transactional(readOnly = true)
public class FundingRoundServiceImpl implements FundingRoundService {

    private final FundingRoundRepository fundingRoundRepository;
    private final SetAsideApplicationRepository applicationRepository;

    public FundingRoundServiceImpl(FundingRoundRepository fundingRoundRepository,
                                   SetAsideApplicationRepository applicationRepository) {
        this.fundingRoundRepository = fundingRoundRepository;
        this.applicationRepository  = applicationRepository;
    }

    // ------------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------------

    @Override
    public List<FundingRound> findAll() {
        return fundingRoundRepository.findAllByOrderByFiscalYearDesc();
    }

    @Override
    public Optional<FundingRound> findById(Long id) {
        return fundingRoundRepository.findById(id);
    }

    @Override
    public Optional<FundingRound> findByIdWithApplications(Long id) {
        return fundingRoundRepository.findByIdWithApplications(id);
    }

    @Override
    public List<FundingRound> findByStatus(FundingRound.Status status) {
        if (status == null) return findAll();
        return fundingRoundRepository.findByStatusOrderByFiscalYearDesc(status);
    }

    @Override
    public List<SetAsideApplication> getReservationsForRound(Long fundingRoundId) {
        if (fundingRoundId == null) return Collections.emptyList();
        // Verify the round exists before querying its applications
        if (!fundingRoundRepository.existsById(fundingRoundId)) {
            throw new ResourceNotFoundException("FundingRound", fundingRoundId);
        }
        return applicationRepository.findByFundingRoundIdOrderByCreatedAtDesc(fundingRoundId);
    }

    // ------------------------------------------------------------------
    // Commands
    // ------------------------------------------------------------------

    @Override
    @Transactional
    public FundingRound createRound(String name, Integer fiscalYear, String description,
                                    LocalDate openDate, LocalDate closeDate, BigDecimal totalBudget) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Funding round name is required", ErrorCodes.VALIDATION_FAILED,
                Collections.singletonList(new ValidationException.FieldError("name", name, "must not be blank")));
        }
        if (fiscalYear == null || fiscalYear < 2000 || fiscalYear > 2100) {
            throw new ValidationException("Invalid fiscal year", ErrorCodes.VALIDATION_FAILED,
                Collections.singletonList(new ValidationException.FieldError("fiscalYear", fiscalYear, "must be between 2000 and 2100")));
        }
        if (openDate != null && closeDate != null && closeDate.isBefore(openDate)) {
            throw new ValidationException("Close date must be after open date", ErrorCodes.VALIDATION_FAILED,
                Collections.singletonList(new ValidationException.FieldError("closeDate", closeDate, "must be after openDate")));
        }

        FundingRound round = new FundingRound(name, fiscalYear, openDate, closeDate,
            totalBudget != null ? totalBudget : BigDecimal.ZERO);
        round.setDescription(description);
        return fundingRoundRepository.save(round);
    }

    @Override
    @Transactional
    public FundingRound openRound(Long id) {
        FundingRound round = fundingRoundRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("FundingRound", id));
        if (round.getStatus() != FundingRound.Status.UPCOMING) {
            throw new ValidationException("Only UPCOMING rounds can be opened", ErrorCodes.VALIDATION_FAILED,
                Collections.singletonList(new ValidationException.FieldError("status", round.getStatus(), "must be UPCOMING")));
        }
        round.setStatus(FundingRound.Status.OPEN);
        return fundingRoundRepository.save(round);
    }

    @Override
    @Transactional
    public FundingRound closeRound(Long id) {
        FundingRound round = fundingRoundRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("FundingRound", id));
        if (round.getStatus() != FundingRound.Status.OPEN) {
            throw new ValidationException("Only OPEN rounds can be closed", ErrorCodes.VALIDATION_FAILED,
                Collections.singletonList(new ValidationException.FieldError("status", round.getStatus(), "must be OPEN")));
        }
        round.setStatus(FundingRound.Status.CLOSED);
        return fundingRoundRepository.save(round);
    }
}
