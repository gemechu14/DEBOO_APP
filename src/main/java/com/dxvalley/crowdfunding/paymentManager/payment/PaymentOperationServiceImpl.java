package com.dxvalley.crowdfunding.paymentManager.payment;

import com.dxvalley.crowdfunding.campaign.campaign.Campaign;
import com.dxvalley.crowdfunding.campaign.campaignBankAccount.CampaignBankAccountService;
import com.dxvalley.crowdfunding.exception.customException.PaymentCannotProcessedException;
import com.dxvalley.crowdfunding.paymentManager.account2account.Account2AccountPayment;
import com.dxvalley.crowdfunding.paymentManager.ebirr.EbirrPayment;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.Acc2AccPaymentInitiateRequest;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.Acc2AccPaymentPayRequest;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.PaymentRequest;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.PaymentUpdateReq;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.SimulatedPaymentRequest;
import com.dxvalley.crowdfunding.paymentManager.paymentGateway.PaymentProcessor;
import com.dxvalley.crowdfunding.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentOperationServiceImpl implements PaymentOperationService {
    private final PaymentRepository paymentRepository;
    private final DateTimeFormatter dateTimeFormatter;
    private final PaymentUtils paymentUtils;
    private final Account2AccountPayment account2AccountPayment;
    private final EbirrPayment ebirrPayment;
    private final CampaignBankAccountService campaignBankAccountService;

    @Override
    public JSONObject processPaymentWithEbirr(PaymentRequest paymentRequest) {
//        paymentUtils.validatePaymentPreconditions(paymentRequest.getCampaignId(), PaymentProcessor.EBIRR);
        Payment payment = paymentUtils.createPaymentFromPaymentReqDTO(paymentRequest, PaymentProcessor.EBIRR);
        paymentRepository.save(payment);
        log.info("REQUEST TO EBIRR: {}", payment);
        JSONObject ebirrPaymentResponse = ebirrPayment.processPayment(payment);

        log.info("RESPONSE FROM EBIRR: {}: {}", ebirrPaymentResponse);
        return ebirrPaymentResponse;
    }

    @Override
    public JSONObject account2accountPaymentInitiate(Acc2AccPaymentInitiateRequest acc2AccPaymentInitiateRequest) {
        Payment payment = paymentUtils.createPaymentFromAcc2AccDTO(acc2AccPaymentInitiateRequest);
        paymentRepository.save(payment);

        log.info("ACCOUNT_2_ACCOUNT REQUEST : {}", payment);
        return account2AccountPayment.initiatePayment(payment.getOrderId(), acc2AccPaymentInitiateRequest.getDebitAccountNumber());
    }

    @Override
    public JSONObject account2accountPayment(Acc2AccPaymentPayRequest acc2AccPaymentPayRequest) {
        Payment payment = paymentRepository
                .findPaymentByOrderIdAndPaymentStatus(acc2AccPaymentPayRequest.getTransRef(), PaymentStatus.PENDING)
                .orElseThrow(() -> new PaymentCannotProcessedException("No pending payment found"));

        String otp = acc2AccPaymentPayRequest.getOtp();
        paymentUtils.updatePaymentName(payment);
        return account2AccountPayment.processPayment(payment, otp);
    }


    @Override
    @Transactional
    public ResponseEntity<ApiResponse> updateStatus(String orderId, PaymentUpdateReq paymentUpdateReq) {
        Payment payment = paymentUtils.getPaymentByOrderId(orderId);
        payment.setTransactionId(paymentUpdateReq.getTransactionId());
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setTransactionCompletedDate(LocalDateTime.now().format(dateTimeFormatter));
        paymentRepository.save(payment);
        paymentUtils.updateCampaignFromPayment(payment);
        return ApiResponse.success("Transaction completed successfully");
    }

    // Temporary: no gateway is called. The donation is saved as SUCCESS straight away
    // and the campaign's collected amount and backer count are recalculated.
    // The real E-birr / account-2-account flows above are kept for when the gateways go live.
    @Override
    @Transactional
    public ResponseEntity<ApiResponse> recordSimulatedPayment(SimulatedPaymentRequest request) {
        PaymentProcessor processor = PaymentProcessor.lookup(request.getPaymentProcessor());
        Campaign campaign = paymentUtils.getCampaignById(request.getCampaignId());
        String now = LocalDateTime.now().format(dateTimeFormatter);

        Payment payment = new Payment();
        payment.setCampaign(campaign);
        payment.setUser(paymentUtils.getUserById(request.getUserId()));
        payment.setOrderId(paymentUtils.generateUniqueOrderId(campaign.getFundingType().getName()));
        payment.setAmount(request.getAmount());
        payment.setCurrency("ETB");
        payment.setPayerFullName(request.getFullName());
        if (processor == PaymentProcessor.ACCOUNT_2_ACCOUNT)
            payment.setPaymentAccount(request.getContact());
        else
            payment.setPaymentContactInfo(request.getContact());
        payment.setIsAnonymous(Boolean.TRUE.equals(request.getAnonymous()));
        payment.setPaymentProcessor(processor);
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setTransactionId("SIM_" + payment.getOrderId());
        payment.setTransactionOrderedDate(now);
        payment.setTransactionCompletedDate(now);
        paymentRepository.save(payment);

        log.info("SIMULATED PAYMENT RECORDED: {} {} ETB for campaign {}",
                processor, payment.getAmount(), campaign.getId());
        paymentUtils.updateCampaignFromPayment(payment);
        return ApiResponse.success("Thank you! Your donation was received.");
    }

}
