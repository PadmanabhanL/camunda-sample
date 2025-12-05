package com.sap.tps.rules;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimeBundleProcessingRule implements RuleDefn{

    private String ruleId;

    public TimeBundleProcessingRule(String ruleId) {
        this.ruleId = ruleId;
    }
    @Override
    public String getRuleId() {
        return this.ruleId;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> params) {
        List<Map<String, Object>> timeBundles = (List<Map<String, Object>>) params.get("timeBundles");

        timeBundles.forEach(timeBundle -> {
            timeBundle.put("status", "COMPLETED");
        });

        Map<String, Object> ruleOutput = new HashMap<>();
        ruleOutput.put("timeObjectType", "TimeBundle");
        ruleOutput.put("timeBundles", timeBundles);
        ruleOutput.put("previousTimeObjectType", "TimeRecord");
        System.out.println("TimeBundleProcessingRule executed: " + ruleOutput);
        return Map.of("ruleOutput", ruleOutput);
    }
}
