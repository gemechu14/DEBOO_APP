package com.dxvalley.crowdfunding.paymentManager.paymentDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class Acc2AccPaymentInitiateRequest {
    private Long userId;

    @NotNull
    private Long campaignId;

    @NotNull
    private Double amount;

    @NotBlank
    private String debitAccountNumber;

    private boolean isAnonymous;

    private String firstName;

    private String lastName;
}