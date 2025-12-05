package com.sap.tps.service;

import com.sap.tps.bo.TimeObject;
import com.sap.tps.bo.TimeTemplate;
import com.sap.tps.util.HttpUtil;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TimeRecordBundlingProcessor implements JavaDelegate {
    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        Map<String, Object> existingInput = (Map<String, Object>) delegateExecution.getVariables().get("response");
        Map<String, Object> ruleOutput = (Map<String, Object>) existingInput.getOrDefault("ruleOutput", new HashMap<>());

        String personId = (String) ruleOutput.get("personId");
        String startDate = (String) ruleOutput.get("startDate");
        List<TimeObject> timeRecords = DBQueries.lookup("TimeRecord").loadAll(Map.of("personId", personId, "startDate", startDate));
        Map<String, Object> payload = new HashMap<>();
        payload.put("input", timeRecords);
        payload.put("timeObjectType", "TimeRecord");
        //FIXME Assumption ONLY ONE Time Template
        Optional<TimeTemplate> timeTemplate = timeRecords.stream().map(timeBundle -> timeBundle.getTimeTemplate()).findFirst();

        if (timeTemplate.isPresent()) {
            List<String> ruleNames = timeTemplate.get().getTimeTemplateRuleList().stream().filter(ttr -> ttr.getRuleType().equals("TIME_RECORD_PROCESSING")).map(ttr -> ttr.getRuleName()).collect(Collectors.toList());
            for (String ruleName : ruleNames) {
                String id = HttpUtil.postRequestToRuleService(ruleName, payload);
                delegateExecution.setVariable("ruleAsyncId", id);
                delegateExecution.setVariable("timeRecordOperation", "update");
                delegateExecution.setVariable("checkStatus", "true");
                delegateExecution.setVariable("currentTimeObject", "TimeRecord");
            }
        }
    }
}
