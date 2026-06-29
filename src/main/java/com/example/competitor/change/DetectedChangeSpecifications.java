package com.example.competitor.change;

import com.example.competitor.competitor.SourceType;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

final class DetectedChangeSpecifications {

    private DetectedChangeSpecifications() {
    }

    static Specification<DetectedChange> withFilters(
            Long competitorId,
            SourceType sourceType,
            Instant fromDate,
            Instant toDate,
            boolean significantOnly,
            boolean includeNoChange
    ) {
        return (root, query, criteriaBuilder) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("competitor").get("id"), competitorId));

            if (sourceType != null) {
                predicates.add(criteriaBuilder.equal(root.get("sourceType"), sourceType));
            }
            if (fromDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("detectedAt"), fromDate));
            }
            if (toDate != null) {
                predicates.add(criteriaBuilder.lessThan(root.get("detectedAt"), toDate));
            }
            if (significantOnly) {
                predicates.add(criteriaBuilder.isTrue(root.get("significant")));
            }
            if (!includeNoChange) {
                predicates.add(criteriaBuilder.not(root.get("changeStatus").in(
                        ChangeStatus.NO_CHANGE,
                        ChangeStatus.FIRST_SNAPSHOT
                )));
            }

            return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }
}
