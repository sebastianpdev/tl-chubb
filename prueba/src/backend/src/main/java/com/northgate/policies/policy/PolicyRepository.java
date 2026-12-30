package com.northgate.policies.policy;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.Repository;

/** Deliberately has no delete methods. */
public interface PolicyRepository extends Repository<Policy, Long> {

    Policy saveAndFlush(Policy policy);

    Optional<Policy> findById(Long id);

    /** Locks the policy so that two changes cannot be validated against the same state. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Policy> findWithLockById(Long id);
}
