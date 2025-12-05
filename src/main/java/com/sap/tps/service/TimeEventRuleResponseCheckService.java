package com.sap.tps.service;

import com.sap.tps.util.ControllerUtils;
import com.sap.tps.util.HttpUtil;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import java.time.LocalDateTime;
import java.util.Map;

public class TimeEventRuleResponseCheckService implements JavaDelegate {

    @Override
    public void execute(DelegateExecution delegateExecution) {

        System.out.println(LocalDateTime.now() + " ["+Thread.currentThread().getName()+"] " + delegateExecution.getVariables());

        if ("TimeEvent".equals(delegateExecution.getVariable("currentTimeObject")) && delegateExecution.hasVariable("checkStatus") && Boolean.parseBoolean((String) delegateExecution.getVariable("checkStatus"))) {
            String ruleAsyncId = (String) delegateExecution.getVariable("ruleAsyncId");
            String response = HttpUtil.checkRuleExecutionStatus(ruleAsyncId);
            Map<String, Object> responseMap = ControllerUtils.gson.fromJson(response, Map.class);
            if (!responseMap.isEmpty()) {
                delegateExecution.setVariable("responseStatus", 200);
                delegateExecution.setVariable("response", responseMap);
                delegateExecution.setVariable("checkStatus", false);
            } else {
                delegateExecution.setVariable("responseStatus", 400);
            }
        }
    }
}
