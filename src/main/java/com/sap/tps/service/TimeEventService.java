package com.sap.tps.service;

import com.google.gson.reflect.TypeToken;
import com.sap.tps.bo.*;
import com.sap.tps.util.ControllerUtils;
import com.sap.tps.util.HttpUtil;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TimeEventService implements JavaDelegate, TimeObjectService<TimeEvent> {


    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {


        Map<String, Object> contextVariables = delegateExecution.getVariables();

        System.out.println(LocalDateTime.now() + " ["+Thread.currentThread().getName() + "] " + "Inside TimeEventService: Context Variables: " + contextVariables);

        if ("save".equals(contextVariables.get("operation"))) {
            delegateExecution.setVariable("currentTimeObject", "TimeEvent");
            List<String> ruleNames = saveTimeObject(contextVariables, (String) contextVariables.get("timeObjectType"));

           /* Map<String, Object> payload = (Map<String, Object>) delegateExecution.getVariables().get("input");
            //FIXME - Considers ONLY ONE RULE
            for (String rule: ruleNames) {
                String id = HttpUtil.postRequestToRuleService(rule, payload);
                delegateExecution.setVariable("ruleAsyncId", id);
                delegateExecution.setVariable("operation", "update");
                delegateExecution.setVariable("timeRecordOperation", "save");
                delegateExecution.setVariable("checkStatus", "true");
            }*/
        }

    }

    private final List<TimeEvent> timeEvents = new ArrayList<>();

    public TimeEventService() {
    }

    @Override
    public String getTimeObjectName() {
        return "TimeEvent";
    }

    @Override
    public List<TimeEvent> loadAll(Map<String, Object> params) {

        return timeEvents.stream().filter(t -> t.getPersonId().equals(params.get("personId")) && t.getStartDate().equals(params.get("startDate"))).collect(Collectors.toList());
    }

    public <T extends TimeObject> void addTimeEvent(TimeEvent timeEvent) {
        this.timeEvents.add(timeEvent);
    }

    public <T extends TimeObject> void updateTimeEvent(TimeEvent timeEvent) {
        this.timeEvents.removeIf(te -> te.getId().equals(timeEvent.getId()));
        this.timeEvents.add(timeEvent);
    }

    @Override
    public void save(List<TimeEvent> timeObjects) {
        timeObjects.forEach(this::addTimeEvent);
    }

    @Override
    public void update(List<TimeEvent> timeObjects) {
        timeObjects.forEach(this::updateTimeEvent);
    }


}
