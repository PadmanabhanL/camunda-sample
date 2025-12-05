package com.sap.tps.service;

import com.sap.tps.bo.TimeBundle;
import com.sap.tps.bo.TimeObject;
import com.sap.tps.bo.TimeRecord;
import com.sap.tps.config.ProcessEngineProvider;
import com.sap.tps.util.ControllerUtils;
import com.sap.tps.util.HttpUtil;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimeBundleService implements JavaDelegate, TimeObjectService<TimeBundle> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void execute(DelegateExecution delegateExecution) {
        Map<String, Object> contextVariables = delegateExecution.getVariables();
        System.out.println(LocalDateTime.now() + " [" + Thread.currentThread().getName() + "] " + "Entering TBService DelegateExecution. ContextVariables : " + contextVariables);
        delegateExecution.setVariable("currentTimeObject", "TimeBundle");
        delegateExecution.setVariable("timeObjectType", "TimeBundle");
        contextVariables.put("timeObjectType", "TimeBundle");
        if ("save".equals(contextVariables.get("timeBundleOperation"))) {
            saveTimeObject(contextVariables, "TimeBundle");
            delegateExecution.setVariable("tbPublish", true);
        } else if ("update".equals(contextVariables.get("timeBundleOperation"))) {
            delegateExecution.setVariable("currentTimeObject", "End");
            delegateExecution.setVariable("tbPublish", false);
            System.out.println(LocalDateTime.now()  + " [" + Thread.currentThread().getName() + "] CurrentActivityName:"+delegateExecution.getProcessInstance().getCurrentActivityName() +" ParentActivity Name:"+delegateExecution.getProcessInstance().getParentId());
            Map<String, Object> response = (Map<String, Object>) contextVariables.get("response");
            Map<String, Object> ruleOutput = (Map<String, Object>) response.get("ruleOutput");
            List<Map<String, Object>> timeBundlesMap = (List<Map<String, Object>>) ruleOutput.get("timeBundles");
            List<TimeBundle> timeBundles = new ArrayList<>();
            timeBundlesMap.forEach(timeBundleMap -> {
                timeBundles.add(ControllerUtils.gson.fromJson(ControllerUtils.gson.toJson(timeBundleMap), TimeBundle.class));
            });

            TimeBundle timeBundle = timeBundles.get(0);
            update(timeBundles);
            System.out.println(LocalDateTime.now() + " ["+Thread.currentThread().getName() + "] "+"TimeBundleService update:" + timeBundle.getStartDate() + " Status:" + timeBundle.getStatus());
        }

    }

    private final List<TimeBundle> timeBundles;

    public TimeBundleService() {
        this.timeBundles = new ArrayList<>();
    }

    @Override
    public String getTimeObjectName() {
        return "TimeBundle";
    }

    @Override
    public List<TimeBundle> loadAll(Map<String, Object> params) {
        String personId = (String) params.get("personId");
        return timeBundles.stream().filter(t -> t.getPersonId().equals(personId) && t.getStartDate().equals(params.get("startDate"))).toList();
    }

    @Override
    public void save(List<TimeBundle> timeObjects) {
        System.out.println("TimeBundleService.save");
        timeObjects.forEach(this::addTimeBundle);
    }

    public <T extends TimeObject> void addTimeBundle(TimeBundle timeBundle) {
        System.out.println("Persisting Time Bundle: " + timeBundle);
        this.timeBundles.add(timeBundle);
    }

    public <T extends TimeObject> void updateTimeBundle(TimeBundle timeBundle) {
        this.timeBundles.removeIf(tr -> tr.getId().equals(timeBundle.getId()));
        this.timeBundles.add(timeBundle);


    }

    @Override
    public void update(List<TimeBundle> timeObjects) {
        timeObjects.forEach(this::updateTimeBundle);
    }
}
