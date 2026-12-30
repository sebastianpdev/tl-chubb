package com.northgate.policies.policy;

import java.time.LocalDate;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

/** Deliberately has no delete methods. */
public interface PolicyRepository extends Repository<Policy, Long> {

    Policy saveAndFlush(Policy policy);

    Optional<Policy> findById(Long id);

    /** Status is not stored, so this mirrors {@link Policy#statusOn}. */
    @Query("""
            select p from Policy p
            where (lower(p.businessName) like :pattern escape '!' or lower(p.policyNumber) like :pattern escape '!')
              and (:status is null
                or (:status = 'CANCELLED' and p.cancellationDate is not null)
                or (p.cancellationDate is null and (
                       (:status = 'ACTIVE' and p.endDate >= :today)
                    or (:status = 'EXPIRED' and p.endDate < :today))))
            """)
    Page<Policy> search(String pattern, String status, LocalDate today, Pageable pageable);

    /** Locks the policy so that two changes cannot be validated against the same state. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Policy> findWithLockById(Long id);
}
