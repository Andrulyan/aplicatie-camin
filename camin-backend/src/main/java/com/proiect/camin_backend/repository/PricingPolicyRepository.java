package com.proiect.camin_backend.repository;

import com.proiect.camin_backend.model.PricingPolicy;
import com.proiect.camin_backend.model.FundingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PricingPolicyRepository extends JpaRepository<PricingPolicy, Long> {
    
    Optional<PricingPolicy> findByFundingType(FundingType fundingType);
    
    boolean existsByFundingType(FundingType fundingType);
}
