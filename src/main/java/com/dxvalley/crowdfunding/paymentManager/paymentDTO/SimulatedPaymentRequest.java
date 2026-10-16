package com.dxvalley.crowdfunding.paymentManager.paymentDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

// Temporary: records a donation without going through a real payment gateway.
@Data
public class SimulatedPaymentRequest {
    private Long userId;

    private @NotNull(message = "Campaign ID cannot be null")
    Long campaignId;

    private @NotNull(message = "Amount cannot be null")
    @Positive(message = "Amount must be greater than zero")
    Double amount;

    // EBIRR or ACCOUNT_2_ACCOUNT
    @NotBlank(message = "Payment processor cannot be blank")
    private String paymentProcessor;

    // Phone number (E-birr) or account number (Coopbank)
    private String contact;

    private String fullName;

    private Boolean anonymous;
}
