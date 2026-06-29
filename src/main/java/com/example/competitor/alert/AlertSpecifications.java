package com.example.competitor.alert;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class AlertSpecifications {

    private AlertSpecifications() {
    }

    public static Specification<Alert> withFilter(AlertFilter filter, Long competitorId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (competitorId != null) {
                predicates.add(cb.equal(root.get("competitor").get("id"), competitorId));
            }

            if (filter != null && filter != AlertFilter.ALL) {
                switch (filter) {
                    case UNREAD -> {
                        predicates.add(cb.isNull(root.get("readAt")));
                        predicates.add(cb.isNull(root.get("dismissedAt")));
                    }
                    case READ -> predicates.add(cb.isNotNull(root.get("readAt")));
                    case DISMISSED -> predicates.add(cb.isNotNull(root.get("dismissedAt")));
                    case ALL -> {
                    }
                }
            }

            return predicates.isEmpty() ? cb.conjunction() : cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
