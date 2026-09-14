package com.enviro.assessment.junior.thabo.repository;

import com.enviro.assessment.junior.thabo.entity.Withdrawal;
import com.enviro.assessment.junior.thabo.entity.WithdrawalStatus;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

/**
 * Builds dynamic WHERE clauses for withdrawal history / CSV export filtering.
 */
public final class WithdrawalSpecifications {

    private WithdrawalSpecifications() {
    }

    public static Specification<Withdrawal> investorIdEquals(Long investorId) {
        return (root, query, cb) -> {
            if (investorId == null) {
                return cb.conjunction();
            }
            Join<Object, Object> product = root.join("product");
            return cb.equal(product.get("investor").get("id"), investorId);
        };
    }

    public static Specification<Withdrawal> productIdEquals(Long productId) {
        return (root, query, cb) -> productId == null
                ? cb.conjunction()
                : cb.equal(root.get("product").get("id"), productId);
    }

    public static Specification<Withdrawal> statusEquals(WithdrawalStatus status) {
        return (root, query, cb) -> status == null
                ? cb.conjunction()
                : cb.equal(root.get("status"), status);
    }

    public static Specification<Withdrawal> requestDateFrom(LocalDateTime from) {
        return (root, query, cb) -> from == null
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.get("requestDate"), from);
    }

    public static Specification<Withdrawal> requestDateTo(LocalDateTime to) {
        return (root, query, cb) -> to == null
                ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.get("requestDate"), to);
    }
}
