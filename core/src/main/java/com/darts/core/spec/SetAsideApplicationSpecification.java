package com.darts.core.spec;

import com.darts.core.domain.SetAsideApplication;
import com.darts.core.dto.ApplicationFilterRequest;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory of Spring Data JPA {@link Specification} instances for
 * {@link SetAsideApplication} entities.
 */
public final class SetAsideApplicationSpecification {

    private SetAsideApplicationSpecification() {
    }

    public static Specification<SetAsideApplication> from(ApplicationFilterRequest filter) {
        return (Root<SetAsideApplication> root,
                CriteriaQuery<?> query,
                CriteriaBuilder cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (filter.getMemberId() != null && !filter.getMemberId().trim().isEmpty()) {
                predicates.add(cb.equal(root.get("memberId"), filter.getMemberId().trim()));
            }

            if (filter.getInstitutionName() != null && !filter.getInstitutionName().trim().isEmpty()) {
                String pattern = "%" + filter.getInstitutionName().trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("institutionName")), pattern));
            }

            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }

            if (filter.getFiscalYear() != null) {
                predicates.add(cb.equal(root.get("fiscalYear"), filter.getFiscalYear()));
            }

            if (filter.getTotalAmountMin() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalAmount"), filter.getTotalAmountMin()));
            }
            if (filter.getTotalAmountMax() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalAmount"), filter.getTotalAmountMax()));
            }

            if (filter.getSubmissionDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("submissionDate"), filter.getSubmissionDateFrom()));
            }
            if (filter.getSubmissionDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("submissionDate"), filter.getSubmissionDateTo()));
            }

            return predicates.isEmpty()
                    ? cb.conjunction()
                    : cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
