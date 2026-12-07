package com.minibank.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.math.BigDecimal;

@ConfigurationProperties(prefix = "minibank")
public class MinibankProperties {

    private BigDecimal largeTransferThreshold = new BigDecimal("10000.00");

    public BigDecimal getLargeTransferThreshold() {
        return largeTransferThreshold;
    }

    public void setLargeTransferThreshold(BigDecimal largeTransferThreshold) {
        this.largeTransferThreshold = largeTransferThreshold;
    }
}
