package com.servicehub.amc.repository;


import com.servicehub.amc.entity.AmcSubscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AmcSubscriptionRepository extends JpaRepository<AmcSubscription, Long> {

    @EntityGraph(attributePaths = "amcPlan")
    Page<AmcSubscription> findByCustomerId(Long customerId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "amcPlan")
    Page<AmcSubscription> findAll(Pageable pageable);
}
