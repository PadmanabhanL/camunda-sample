package com.sap.tps.service;

import com.sap.tps.util.ControllerUtils;
import com.sap.tps.util.HttpUtil;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import java.util.Map;

public class TimeBundleRuleResponseCheckService implements JavaDelegate {
    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        if ("TimeBundle".equals(delegateExecution.getVariable("currentTimeObject")) && delegateExecution.hasVariable("checkStatus") && Boolean.parseBoolean((String) delegateExecution.getVariable("checkStatus"))) {
            String ruleAsyncId = (String) delegateExecution.getVariable("ruleAsyncId");
            String response = HttpUtil.checkRuleExecutionStatus(ruleAsyncId);
            Map<String, Object> responseMap = ControllerUtils.gson.fromJson(response, Map.class);
            if (!responseMap.isEmpty()) {
                delegateExecution.setVariable("tbResponseStatus", 200);
                delegateExecution.setVariable("response", responseMap);
                delegateExecution.setVariable("checkStatus", false);
                delegateExecution.setVariable("timeBundleOperation", "update");
            } else {
                delegateExecution.setVariable("tbResponseStatus", 400);
            }
        }
    }
}
