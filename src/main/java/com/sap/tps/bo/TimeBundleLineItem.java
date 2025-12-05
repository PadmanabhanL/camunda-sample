package com.sap.tps.bo;

import java.math.BigDecimal;
import java.util.Map;

public class TimeBundleLineItem {

    private String timeBundleLineItemId;

    private BigDecimal hours;

    private Map<String, Object> attributes;

    public String getTimeBundleLineItemId() {
        return timeBundleLineItemId;
    }

    public void setTimeBundleLineItemId(String timeBundleLineItemId) {
        this.timeBundleLineItemId = timeBundleLineItemId;
    }

    public BigDecimal getHours() {
        return hours;
    }

    public void setHours(BigDecimal hours) {
        this.hours = hours;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }
}
