package com.sap.tps.service;


import com.sap.tps.bo.TimeTemplate;

import java.util.ArrayList;
import java.util.List;

public class TimeTemplateService {

    public final List<TimeTemplate> timeTemplates = new ArrayList<>();

    public void addTimeTemplate(TimeTemplate timeTemplate) {
        timeTemplates.add(timeTemplate);
    }

    public List<TimeTemplate> getTimeTemplates() {
        return timeTemplates;
    }

    public TimeTemplate getTemplateById(String id) {
        return timeTemplates.stream().filter(timeTemplate -> timeTemplate.getTimeTemplateId().equals(id)).findAny().orElse(null);
    }

    private TimeTemplateService() {}

    private static volatile TimeTemplateService timeTemplateService;

    public static TimeTemplateService getInstance() {
        if (timeTemplateService == null) {
            synchronized (TimeTemplateService.class) {
                if (timeTemplateService == null) {
                    timeTemplateService = new TimeTemplateService();
                }
            }
            return timeTemplateService;

        }
        return timeTemplateService;
    }
}
