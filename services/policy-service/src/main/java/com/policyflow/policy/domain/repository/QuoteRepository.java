package com.policyflow.policy.domain.repository;

import com.policyflow.policy.domain.model.Quote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QuoteRepository extends JpaRepository<Quote, UUID> {
    List<Quote> findByCustomerId(UUID customerId);
    Optional<Quote> findByQuoteId(UUID quoteId);
    List<Quote> findByStatus(Quote.QuoteStatus status);
}