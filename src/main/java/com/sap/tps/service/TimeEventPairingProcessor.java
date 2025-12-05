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

public class TimeEventPairingProcessor implements JavaDelegate {
    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        Map<String, Object> payload = (Map<String, Object>) delegateExecution.getVariables().get("input");
        String personId = (String) payload.get("personId");
        String startDate = (String) payload.get("startDate");
        List<TimeObject> timeEvents = DBQueries.lookup("TimeEvent").loadAll(Map.of("personId", personId, "startDate", startDate));
        Map<String, Object> rulePayload = new HashMap<>();
        rulePayload.put("input", timeEvents);
        rulePayload.put("timeObjectType", "TimeEvent");
        //FIXME Assumption ONLY ONE Time Template
        Optional<TimeTemplate> timeTemplate = timeEvents.stream().map(timeEvent
                -> timeEvent.getTimeTemplate()).findFirst();

        if (timeTemplate.isPresent()) {
            List<String> ruleNames = timeTemplate.get().getTimeTemplateRuleList().stream().filter(ttr -> ttr.getRuleType().equals("TIME_RECORD_PROCESSING")).map(ttr -> ttr.getRuleName()).collect(Collectors.toList());
            for (String ruleName : ruleNames) {
                String id = HttpUtil.postRequestToRuleService(ruleName, payload);
                delegateExecution.setVariable("ruleAsyncId", id);
                delegateExecution.setVariable("operation", "update");
                delegateExecution.setVariable("timeRecordOperation", "save");
                delegateExecution.setVariable("checkStatus", "true");
            }
        }
    }
}
