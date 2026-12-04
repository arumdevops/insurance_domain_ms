package com.policyflow.rating.application.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuoteEvaluationResponse {

    private String decision; // APPROVE, REJECT, REFER_TO_UNDERWRITER
    private BigDecimal premiumAdjustmentFactor; // multiplicative factor to apply to base premium
}