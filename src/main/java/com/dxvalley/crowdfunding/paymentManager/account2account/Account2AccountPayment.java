package com.dxvalley.crowdfunding.paymentManager.account2account;

import com.dxvalley.crowdfunding.exception.customException.PaymentCannotProcessedException;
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
public class Account2AccountPayment {
    @Value(value = "${payment.acc2acc.payment.initiate}")
    private String INITIATE_URL;
    @Value(value = "${payment.acc2acc.payment.funstransfer}")
    private String PAYMENT_URL;
    private final HttpProcessor httpProcessor;
    private final PaymentUtils paymentUtils;
    private final PaymentRepository paymentRepository;
    private final Acc2AccPaymentToken acc2AccPaymentToken;
    private final DateTimeFormatter dateTimeFormatter;

    public Account2AccountPayment(HttpProcessor httpProcessor, PaymentUtils paymentUtils, PaymentRepository paymentRepository, Acc2AccPaymentToken acc2AccPaymentToken, DateTimeFormatter dateTimeFormatter) {
        this.httpProcessor = httpProcessor;
        this.paymentUtils = paymentUtils;
        this.paymentRepository = paymentRepository;
        this.acc2AccPaymentToken = acc2AccPaymentToken;
        this.dateTimeFormatter = dateTimeFormatter;
    }

    public JSONObject initiatePayment(String orderRef, String debitAccountNumber) {
        try {
            String token = acc2AccPaymentToken.getPaymentToken();

            JSONObject payload = new JSONObject();
            payload.put("accountNumber", debitAccountNumber);

            RequestBuilder builder = new RequestBuilder("POST");
            builder.addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer " + token)
                    .setBody(payload.toString())
                    .setUrl(INITIATE_URL)
                    .build();

            JSONObject resp = httpProcessor.jsonRequestProcessor(builder);
            if (resp.getString("StatusCode").equals("200")) {
                return new JSONObject()
                        .put("transRef", orderRef)
                        .put("message", "Success");

            } else
                throw new PaymentCannotProcessedException("Currently, we can't process account to account payments.");

        } catch (Exception ex) {
            log.error("Error message: {}.", ex.getMessage());
            throw new PaymentCannotProcessedException("Currently, we can't process account to account payments.");
        }
    }


    public JSONObject processPayment(Payment payment, String otp) {
        try {
            String token = acc2AccPaymentToken.getPaymentToken();

            JSONObject payload = new JSONObject();
            payload.put("serviceCode", "950000");
            payload.put("channel", "USSD");
            payload.put("serviceName", "PaymentServiceEsb");
            payload.put("ofsMessageId", payment.getOrderId());
            payload.put("debitAmount", payment.getAmount());
            payload.put("debitAccountNumber", payment.getPaymentAccount());
            payload.put("creditAccountNumber", "1000089352731");
            payload.put("paymentMethodCode", "COOPFT001");
            payload.put("paymentSourceName", "DEBOO");
            payload.put("otpNumber", otp);

            RequestBuilder builder = new RequestBuilder("POST");
            builder.addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer " + token)
                    .setBody(payload.toString())
                    .setUrl(PAYMENT_URL)
                    .build();

            JSONObject resp = httpProcessor.jsonRequestProcessor(builder);
            JSONObject resBody = new JSONObject(resp.getString("ResponseBody"));

            if (resp.getString("StatusCode").equals("200") && resBody.getInt("statusCode") == 200) {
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
            throw new PaymentCannotProcessedException("Currently, we can't process account to account payments.");
        }
    }
}



