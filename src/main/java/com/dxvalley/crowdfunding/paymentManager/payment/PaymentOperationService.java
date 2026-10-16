package com.dxvalley.crowdfunding.paymentManager.payment;

import com.dxvalley.crowdfunding.paymentManager.paymentDTO.Acc2AccPaymentInitiateRequest;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.Acc2AccPaymentPayRequest;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.PaymentRequest;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.PaymentUpdateReq;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.SimulatedPaymentRequest;
import com.dxvalley.crowdfunding.utils.ApiResponse;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;

public interface PaymentOperationService {
    JSONObject processPaymentWithEbirr(PaymentRequest paymentRequest);

    ResponseEntity<ApiResponse> updateStatus(String orderId, PaymentUpdateReq paymentUpdateReq);

    JSONObject account2accountPaymentInitiate(Acc2AccPaymentInitiateRequest acc2AccPaymentInitiateRequest);

    JSONObject account2accountPayment(Acc2AccPaymentPayRequest acc2AccPaymentPayRequest);

    ResponseEntity<ApiResponse> recordSimulatedPayment(SimulatedPaymentRequest simulatedPaymentRequest);
}