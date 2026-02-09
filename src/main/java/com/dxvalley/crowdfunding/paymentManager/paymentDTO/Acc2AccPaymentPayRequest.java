package com.dxvalley.crowdfunding.paymentManager.paymentDTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class Acc2AccPaymentPayRequest {

    @NotBlank
    private String otp;

    @NotBlank
    private String transRef;
}