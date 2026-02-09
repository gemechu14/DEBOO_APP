package com.dxvalley.crowdfunding.paymentManager.ebirr;

import com.dxvalley.crowdfunding.exception.customException.PaymentCannotProcessedException;
import com.dxvalley.crowdfunding.paymentManager.account2account.Acc2AccPaymentToken;
import com.dxvalley.crowdfunding.paymentManager.payment.Payment;
import com.dxvalley.crowdfunding.paymentManager.payment.PaymentRepository;
import com.dxvalley.crowdfunding.paymentManager.payment.PaymentStatus;
import com.dxvalley.crowdfunding.paymentManager.payment.PaymentUtils;
import com.dxvalley.crowdfunding.utils.HttpProcessor;
import lombok.extern.slf4j.Slf4j;
import org.asynchttpclient.RequestBuilder;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class EbirrPayment {
    @Value(value = "${payment.acc2acc.payment.ebirr}")
    private String PAYMENT_URL;
    private final HttpProcessor httpProcessor;
    private final PaymentUtils paymentUtils;
    private final PaymentRepository paymentRepository;
    private final Acc2AccPaymentToken acc2AccPaymentToken;
    private final DateTimeFormatter dateTimeFormatter;

    public EbirrPayment(HttpProcessor httpProcessor, PaymentUtils paymentUtils, PaymentRepository paymentRepository, Acc2AccPaymentToken acc2AccPaymentToken, DateTimeFormatter dateTimeFormatter) {
        this.httpProcessor = httpProcessor;
        this.paymentUtils = paymentUtils;
        this.paymentRepository = paymentRepository;
        this.acc2AccPaymentToken = acc2AccPaymentToken;
        this.dateTimeFormatter = dateTimeFormatter;
    }


    public JSONObject processPayment(Payment payment) {
        try {
            String token = acc2AccPaymentToken.getPaymentToken();

            JSONObject payload = new JSONObject();
            payload.put("requestId", payment.getOrderId());
            payload.put("debitAccountNumber", payment.getPaymentContactInfo());
            payload.put("amount", payment.getAmount());
            payload.put("referenceId", payment.getOrderId());
            payload.put("invoiceId", payment.getOrderId());
            payload.put("paymentMethod", "EBIRR");
            payload.put("paymentServiceCode", "EBIR00101");
            payload.put("paymentSourceName", "DEBOO");

            RequestBuilder builder = new RequestBuilder("POST");
            builder.addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer " + token)
                    .setBody(payload.toString())
                    .setUrl(PAYMENT_URL)
                    .build();

            JSONObject resp = httpProcessor.jsonRequestProcessor(builder);
            JSONObject resBody = new JSONObject(resp.getString("ResponseBody"));

            if (resp.getString("StatusCode").equals("200") && resBody.getString("state").equals("APPROVED")) {
                payment.setPaymentStatus(PaymentStatus.SUCCESS);
                payment.setTransactionCompletedDate(LocalDateTime.now().format(dateTimeFormatter));
                paymentRepository.save(payment);
                paymentUtils.updateCampaignFromPayment(payment);
            } else {
                payment.setPaymentStatus(PaymentStatus.FAILED);
                paymentRepository.save(payment);
            }

            return resBody;
        } catch (Exception ex) {
            log.error("Error message: {}.", ex.getMessage());
            throw new PaymentCannotProcessedException("Currently, we can't process payment with ebirr");
        }
    }
}



