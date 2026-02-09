package com.dxvalley.crowdfunding.paymentManager.ebirr;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix = "ebirr")
@Getter
@Setter
public class EbirrProperties {
    private String clientId;
    private String secrateKey;
    private String apiKey;
    private String url;
}

