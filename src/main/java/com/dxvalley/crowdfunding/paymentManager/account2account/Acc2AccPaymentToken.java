package com.dxvalley.crowdfunding.paymentManager.account2account;

import com.dxvalley.crowdfunding.exception.customException.PaymentCannotProcessedException;
import com.dxvalley.crowdfunding.utils.HttpProcessor;
import lombok.extern.slf4j.Slf4j;
import org.asynchttpclient.RequestBuilder;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class Acc2AccPaymentToken {
    @Value(value = "${payment.acc2acc.payment.token}")
    private String TOKEN_URL;
    private final HttpProcessor httpProcessor;

    public Acc2AccPaymentToken(HttpProcessor httpProcessor) {
        this.httpProcessor = httpProcessor;
    }

    public String getPaymentToken() {
        try {
            JSONObject payload = new JSONObject();
            payload.put("userName", "deboo@coop.com");
            payload.put("password", "qawsqaws@123");

            RequestBuilder builder = new RequestBuilder("POST");
            builder.addHeader("Content-Type", "application/json")
                    .setBody(payload.toString())
                    .setUrl(TOKEN_URL)
                    .build();

            JSONObject resp = httpProcessor.jsonRequestProcessor(builder);

            if (resp.getString("StatusCode").equals("200"))
                return new JSONObject(resp.getString("ResponseBody"))
                        .getString("access_token");
            else
                throw new PaymentCannotProcessedException("Currently, we can't process account to account payments.");

        } catch (Exception ex) {
            log.error("Error message: {}.", ex.getMessage());
            throw new PaymentCannotProcessedException("Currently, we can't process account to account payments.");
        }
    }

}



