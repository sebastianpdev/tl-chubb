package com.northgate.policies.policy;

import java.util.Optional;

import org.springframework.data.repository.Repository;

/** Deliberately has no delete methods. */
public interface PolicyRepository extends Repository<Policy, Long> {

    Policy saveAndFlush(Policy policy);

    Optional<Policy> findById(Long id);
}
