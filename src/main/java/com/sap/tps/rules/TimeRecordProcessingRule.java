package com.sap.tps.rules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimeRecordProcessingRule implements RuleDefn {

    //TODO Retrieve these thresholds from context
    private static final int ST_DAY_THRESHOLD = 8;
    private static final int OT_DAY_THRESHOLD = 14;

    private final String ruleId;


    public TimeRecordProcessingRule(String ruleId) {
        this.ruleId = ruleId;
    }


    @Override
    public String getRuleId() {
        return this.ruleId;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> params) {

        List<Map<String, Object>> timeRecords = (List<Map<String, Object>>) params.get("input");

        String startDate = (String) timeRecords.get(0).get("startDate");

        double totalHours = timeRecords.stream().map(tr -> (double) tr.get("hours")).reduce(0.0, Double::sum);

        double stHours = (totalHours > ST_DAY_THRESHOLD ? ST_DAY_THRESHOLD : totalHours);

        double remainingHrs = totalHours - stHours;

        double otHours = 0;
        if (remainingHrs > 0) {
            otHours = remainingHrs;
        }
        Map<String, Object> timeBundle = new HashMap<>();
        Map<String, Object> stLineItem = generateLineItem(stHours, "ST");

        var timeBundleLineItems = new ArrayList<>();
        timeBundleLineItems.add(stLineItem);

        if (otHours > 0) {
            Map<String, Object> otLineItem = generateLineItem(otHours, "OT");
            timeBundleLineItems.add(otLineItem);
        }

        double totalTBHours = stHours + otHours;
        timeBundle.put("timeBundleLineItems", timeBundleLineItems);
        timeBundle.put("personId", timeRecords.get(0).get("personId"));
        timeBundle.put("timeTemplateId", timeRecords.get(0).get("timeTemplateId"));
        timeBundle.put("totalHours", totalTBHours);
        timeBundle.put("startDate", startDate);

        timeRecords.forEach(tr -> tr.put("status", "PROCESSED"));

        Map<String, Object> ruleOutput = new HashMap<>();
        ruleOutput.put("timeObjectType", "TimeBundle");
        ruleOutput.put("timeBundle", timeBundle);
        ruleOutput.put("personId", timeBundle.get("personId"));
        ruleOutput.put("previousTimeObjectType", "TimeRecord");
        ruleOutput.put("previousTxnObjects", timeRecords);
        ruleOutput.put("startDate", startDate);
        System.out.println("TR Processing Rule:" + ruleOutput);
        return Map.of("ruleOutput", ruleOutput);
    }

    private Map<String, Object> generateLineItem(double hours, String rateCategory) {
        Map<String, Object> lineItem = new HashMap<>();
        lineItem.put("frequency", "DAILY");
        lineItem.put("hours", hours);
        Map<String, Object> attributes = new HashMap<>();
        lineItem.put("attributes", attributes);
        attributes.put("rateCategory", rateCategory);
        return lineItem;
    }
}
