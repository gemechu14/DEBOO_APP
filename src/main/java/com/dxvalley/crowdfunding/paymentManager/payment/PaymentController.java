package com.dxvalley.crowdfunding.paymentManager.payment;

import com.dxvalley.crowdfunding.paymentManager.paymentDTO.*;
import com.dxvalley.crowdfunding.utils.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment")
@Tag(name = "Payment API", description = "API endpoints for making and retrieving payment information")
public class PaymentController {
    private final PaymentRetrievalService paymentRetrievalService;
    private final PaymentOperationService paymentOperationService;

    @GetMapping("/me")
    public ResponseEntity<List<PaymentResponse>> myPayments() {
        return ResponseEntity.ok(paymentRetrievalService.myPayments());
    }

    @GetMapping("/byCampaign/{campaignId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentByCampaign(@PathVariable Long campaignId) {
        return ResponseEntity.ok(paymentRetrievalService.getPaymentByCampaignId(campaignId));
    }

    @PostMapping(value = "/payWithEbirr", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> payWithEbirr(@RequestBody @Valid PaymentRequest paymentRequest) {
        JSONObject response = paymentOperationService.processPaymentWithEbirr(paymentRequest);
        if (response.getInt("statusCode") == 200)
            return ResponseEntity.ok(response.toString());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.toString());
    }

    @PostMapping(value = "/account-2-account/initiate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> account2accountPaymentInitiate(@RequestBody @Valid Acc2AccPaymentInitiateRequest paymentRequest) {
        JSONObject response = paymentOperationService.account2accountPaymentInitiate(paymentRequest);
        return ResponseEntity.ok(response.toString());
    }

    @PostMapping(value = "/account-2-account/pay", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> account2accountPayment(@RequestBody @Valid Acc2AccPaymentPayRequest paymentRequest) {
        JSONObject response = paymentOperationService.account2accountPayment(paymentRequest);

        if (response.getInt("statusCode") == 200)
            return ResponseEntity.ok(response.toString());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.toString());
    }

    // Temporary: records a donation without calling a payment gateway
    @PostMapping("/simulate")
    public ResponseEntity<ApiResponse> simulatePayment(@RequestBody @Valid SimulatedPaymentRequest simulatedPaymentRequest) {
        return paymentOperationService.recordSimulatedPayment(simulatedPaymentRequest);
    }

    @PutMapping("/updateStatus/{orderId}")
    public ResponseEntity<ApiResponse> updateStatus(@PathVariable String orderId, @RequestBody @Valid PaymentUpdateReq paymentUpdateReq) {
        return paymentOperationService.updateStatus(orderId, paymentUpdateReq);
    }

    public PaymentController(PaymentRetrievalService paymentRetrievalService, PaymentOperationService paymentOperationService) {
        this.paymentRetrievalService = paymentRetrievalService;
        this.paymentOperationService = paymentOperationService;
    }

}
