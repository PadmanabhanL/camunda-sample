package com.sap.tps.bo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TimeTemplate implements Serializable {
    private static final long serialVersionUID = 1L;

    private String timeTemplateId;
    private String effectiveDate;
    private String name;
    private String startTimeObject;
    private String endTimeObject;

    private static final List<TimeTemplateRule> timeTemplateRuleList = new ArrayList<>();

    public TimeTemplate() {
    }

    public TimeTemplate(String timeTemplateId, String effectiveDate, String name, String startTimeObject, String endTimeObject) {
        this.timeTemplateId = timeTemplateId;
        this.effectiveDate = effectiveDate;
        this.name = name;
        this.startTimeObject = startTimeObject;
        this.endTimeObject = endTimeObject;
    }

    public String getTimeTemplateId() {
        return timeTemplateId;
    }

    public void setTimeTemplateId(String timeTemplateId) {
        this.timeTemplateId = timeTemplateId;
    }

    public String getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(String effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStartTimeObject() {
        return startTimeObject;
    }

    public void setStartTimeObject(String startTimeObject) {
        this.startTimeObject = startTimeObject;
    }

    public String getEndTimeObject() {
        return endTimeObject;
    }

    public void setEndTimeObject(String endTimeObject) {
        this.endTimeObject = endTimeObject;
    }

    public List<TimeTemplateRule> getTimeTemplateRuleList() {
        return timeTemplateRuleList.stream().sorted(Comparator.comparingInt(TimeTemplateRule::getSequence)).collect(Collectors.toList());
    }

    public void addTimeTemplateRule(TimeTemplateRule timeTemplateRule) {
        timeTemplateRuleList.add(timeTemplateRule);
    }

    @Override
    public String toString() {
        return "{"+this.timeTemplateId + " " +  this.effectiveDate + " " + this.name + "}";
    }
}