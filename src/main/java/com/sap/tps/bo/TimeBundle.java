package com.sap.tps.bo;


import com.sap.tps.service.TimeTemplateService;

import java.util.List;

public class TimeBundle implements TimeObject {

    private String timeBundleId;

    private List<TimeBundleLineItem> timeBundleLineItems;

    private String timeTemplateId;

    private String personId;

    private transient TimeTemplate timeTemplate;

    private String startDate;

    private String status;

    public String getTimeBundleId() {
        return timeBundleId;
    }

    public void setTimeBundleId(String timeBundleId) {
        this.timeBundleId = timeBundleId;
    }

    public List<TimeBundleLineItem> getTimeBundleLineItems() {
        return timeBundleLineItems;
    }

    public void setTimeBundleLineItems(List<TimeBundleLineItem> timeBundleLineItems) {
        this.timeBundleLineItems = timeBundleLineItems;
    }

    @Override
    public String getPersonId() {
        return this.personId;
    }

    @Override
    public String getTimeTemplateId() {
        return this.timeTemplateId;
    }

    @Override
    public TimeTemplate getTimeTemplate() {
        if (this.timeTemplate == null && this.timeTemplateId != null) {
            return this.timeTemplate = TimeTemplateService.getInstance().getTemplateById(this.timeTemplateId);
        }
        return this.timeTemplate;
    }

    @Override
    public String getId() {
        return timeBundleId;
    }

    public void setTimeTemplateId(String timeTemplateId) {
        this.timeTemplateId = timeTemplateId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

