package com.proiect.camin_backend.service;

import com.proiect.camin_backend.dto.ImportSummary;
import com.proiect.camin_backend.model.PricingPolicy;
import com.proiect.camin_backend.model.FundingType;
import com.proiect.camin_backend.repository.PricingPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminImportPricingService {
    private final PricingPolicyRepository pricingRepo;

    public ImportSummary importCsv(InputStream in) throws IOException {
        CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .build()
                .parse(new InputStreamReader(in, StandardCharsets.UTF_8));

        int created = 0, updated = 0, skipped = 0;
        List<String> errors = new ArrayList<>();

        for (CSVRecord r : parser) {
            try {
                String fundingTypeStr = get(r, "fundingType", true);
                String basePriceStr = get(r, "basePrice", true);

                FundingType fundingType = parseFundingType(fundingTypeStr);
                BigDecimal basePrice = parseBigDecimal(basePriceStr);

                if (basePrice.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("basePrice must be positive: " + basePriceStr);
                }

                // Check if pricing policy already exists for this funding type
                Optional<PricingPolicy> existing = pricingRepo.findByFundingType(fundingType);
                
                if (existing.isPresent()) {
                    // Update existing policy
                    PricingPolicy policy = existing.get();
                    policy.setBasePrice(basePrice);
                    policy.setUpdatedAt(LocalDateTime.now());
                    pricingRepo.save(policy);
                    updated++;
                } else {
                    // Create new policy
                    PricingPolicy policy = PricingPolicy.builder()
                            .fundingType(fundingType)
                            .basePrice(basePrice)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();
                    pricingRepo.save(policy);
                    created++;
                }
            } catch (Exception ex) {
                errors.add("row " + r.getRecordNumber() + ": " + ex.getMessage());
                skipped++;
            }
        }
        return ImportSummary.builder().created(created).updated(updated).skipped(skipped).errors(errors).build();
    }

    private static String get(CSVRecord r, String k, boolean required) {
        String v = r.isMapped(k) ? r.get(k) : null;
        if (v != null) v = v.trim();
        if (required && (v == null || v.isEmpty()))
            throw new IllegalArgumentException("missing required column: " + k);
        return v;
    }

    private static FundingType parseFundingType(String fundingType) {
        if (fundingType == null) throw new IllegalArgumentException("fundingType cannot be null");
        String ft = fundingType.trim().toUpperCase();
        if ("BUDGET".equals(ft) || "B".equals(ft)) return FundingType.BUDGET;
        if ("TAXA".equals(ft) || "T".equals(ft)) return FundingType.TAXA;
        throw new IllegalArgumentException("invalid fundingType: " + fundingType + ". Must be BUDGET or TAXA");
    }

    private static BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("basePrice cannot be null or empty");
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid basePrice format: " + value);
        }
    }
}
