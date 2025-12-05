package com.sap.tps.service;

import com.google.gson.reflect.TypeToken;
import com.sap.tps.bo.*;
import com.sap.tps.util.ControllerUtils;
import com.sap.tps.util.HttpUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public interface TimeObjectService <TimeObject>{

    String getTimeObjectName();

    List<TimeObject> loadAll(Map<String, Object> params);

    void save(List<TimeObject> timeObjects);

    void update(List<TimeObject> timeObjects);

    default List<String> saveTimeObject(Map<String, Object> params, String timeObjectType) {
        TimeObjectService<com.sap.tps.bo.TimeObject> timeObjectService;
        TimeTemplate timeTemplate;
        if ("TimeEvent".equals(timeObjectType)) {
            List<com.sap.tps.bo.TimeObject> freshTimeEvents = new ArrayList<>();
            Map<String, Object> input = (Map<String, Object>) params.get("input");
            String timeEventsJson =  (String) input.get("timeEvents");
            List<TimeEvent> timeEvents = ControllerUtils.gson.fromJson(timeEventsJson, new TypeToken<List<TimeEvent>>() {}.getType());
            freshTimeEvents.addAll(timeEvents);
            timeObjectService = DBQueries.lookup(timeObjectType);
            timeObjectService.save(freshTimeEvents);
            timeTemplate = timeEvents.get(0).getTimeTemplate();
            if (timeTemplate != null) {
                return timeTemplate.getTimeTemplateRuleList().stream()
                        .filter(ttr -> ttr.getRuleType().equals("TIME_EVENT_PAIRING"))
                        .map(TimeTemplateRule::getRuleName).collect(Collectors.toList());
            }
        } else if ("TimeRecord".equals(timeObjectType)) {
            List<com.sap.tps.bo.TimeObject> freshTimeRecords = new ArrayList<>();
            Map<String, Object> response = (Map<String, Object>) params.get("response");
            if (response != null && response.containsKey("ruleOutput")) {
                Map<String, Object> ruleOutput = (Map<String, Object>) response.get("ruleOutput");
                List<Map<String, Object>> list = (List<Map<String, Object>>)ruleOutput.get("timeRecords");
                list.forEach(trMap -> {
                    String trJson = ControllerUtils.gson.toJson(trMap);
                    TimeRecord timeRecord = ControllerUtils.gson.fromJson(trJson, TimeRecord.class);
                    freshTimeRecords.add(timeRecord);
                });
            }
            timeObjectService = DBQueries.lookup(timeObjectType);
            timeObjectService.save(freshTimeRecords);
            timeTemplate = freshTimeRecords.size() > 0 ? freshTimeRecords.get(0).getTimeTemplate() : null;
            if (timeTemplate != null) {
                return timeTemplate.getTimeTemplateRuleList().stream()
                        .filter(ttr -> ttr.getRuleType().equals("TIME_RECORD_PROCESSING"))
                        .map(TimeTemplateRule::getRuleName).collect(Collectors.toList());
            }
        } else if ("TimeBundle".equals(timeObjectType)) {
            List<com.sap.tps.bo.TimeObject> freshTimeBundles = new ArrayList<>();
            Map<String, Object> response = (Map<String, Object>) params.get("response");
            if (response != null && response.containsKey("ruleOutput")) {
                Map<String, Object> ruleOutput = (Map<String, Object>) response.get("ruleOutput");
                Map<String, Object> timeBundleMap = (Map<String, Object>) ruleOutput.get("timeBundle");
                String timeBundlesJson =  ControllerUtils.gson.toJson(timeBundleMap);
                TimeBundle timeBundle = ControllerUtils.gson.fromJson(timeBundlesJson, new TypeToken<TimeBundle>() {}.getType());
                freshTimeBundles.add(timeBundle);
            }
            timeObjectService = DBQueries.lookup(timeObjectType);
            timeObjectService.save(freshTimeBundles);
            timeTemplate = freshTimeBundles.size() > 0 ? freshTimeBundles.get(0).getTimeTemplate() : null;
            if (timeTemplate != null) {
                return timeTemplate.getTimeTemplateRuleList().stream()
                        .filter(ttr -> ttr.getRuleType().equals("TIME_BUNDLE"))
                        .map(TimeTemplateRule::getRuleName).collect(Collectors.toList());
            }
        }

        return new ArrayList<>();
    }
}
