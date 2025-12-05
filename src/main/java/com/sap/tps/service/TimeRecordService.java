package com.sap.tps.service;

import com.sap.tps.bo.TimeObject;
import com.sap.tps.bo.TimeRecord;
import com.sap.tps.util.HttpUtil;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimeRecordService implements JavaDelegate, TimeObjectService<TimeRecord> {
    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        Map<String, Object> contextVariables = delegateExecution.getVariables();
        System.out.println(LocalDateTime.now() + " [" + Thread.currentThread().getName() + "] " +"Entering TRService DelegateExecution. ContextVariables : " + contextVariables);
        delegateExecution.setVariable("currentTimeObject", "TimeRecord");
        delegateExecution.setVariable("timeObjectType", "TimeRecord");
        contextVariables.put("timeObjectType", "TimeRecord");
        System.out.println("Operation: " + delegateExecution.getVariable("timeRecordOperation"));
        if ("save".equals(delegateExecution.getVariable("timeRecordOperation"))) {
            saveTimeObject(contextVariables, "TimeRecord");
            delegateExecution.setVariable("timeBundleOperation", "save");
        }

        //delegateExecution.setVariable("currentTimeObject", "TimeRecord");
    }

    private static final List<TimeRecord> timeRecords  = new ArrayList<>();;

    public TimeRecordService() {
    }

    @Override
    public String getTimeObjectName() {
        return "TimeRecord";
    }

    @Override
    public List<TimeRecord> loadAll(Map<String, Object> params) {
        String personId = (String) params.get("personId");
        //FIXME Consider filtering using date param too
        return timeRecords.stream().filter(t -> t.getPersonId().equals(personId) && t.getStartDate().equals(params.get("startDate"))).toList();
    }

    @Override
    public void save(List<TimeRecord> timeObjects) {
        timeObjects.forEach(this::addTimeRecord);
    }

    public <T extends TimeObject> void addTimeRecord(TimeRecord timeRecord) {
        this.timeRecords.add(timeRecord);
    }

    public <T extends TimeObject> void updateTimeRecord(TimeRecord timeRecord) {
        this.timeRecords.removeIf(tr -> tr.getId().equals(timeRecord.getId()));
        this.timeRecords.add(timeRecord);
    }

    @Override
    public void update(List<TimeRecord> timeObjects) {
        timeObjects.forEach(this::updateTimeRecord);
    }
}
