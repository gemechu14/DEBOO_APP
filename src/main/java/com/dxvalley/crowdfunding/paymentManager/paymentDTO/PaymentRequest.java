package com.dxvalley.crowdfunding.paymentManager.paymentDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {
    private Long userId;

    private @NotNull(message = "Campaign ID cannot be null")
    Long campaignId;

    private @NotNull(message = "Amount cannot be null")
    Double amount;

    @NotBlank
    private String contact;

    private String fullName;

    private String returnUrl;

    private boolean isAnonymous;
}