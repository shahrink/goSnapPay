package com.gosnappay.billing;

import com.gosnappay.billing.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BillingRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findById(Long id);
    List<Subscription> findByNextBillingDateAndActive(LocalDate date, boolean active);
}
