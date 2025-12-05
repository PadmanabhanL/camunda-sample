package com.sap.tps;

import com.sap.tps.bo.*;
import com.sap.tps.config.ProcessEngineProvider;
import com.sap.tps.rules.RuleDefn;
import com.sap.tps.rules.TimeBundleProcessingRule;
import com.sap.tps.rules.TimeEventPairingRule;
import com.sap.tps.rules.TimeRecordProcessingRule;
import com.sap.tps.service.*;
import com.sap.tps.util.ControllerUtils;
import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.model.dmn.instance.Rule;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * @author rjaywant
 *
 */
public class TpsMain {

    private static final List<Resource> resources = new ArrayList<>();

    private static final ExecutorService executorService = Executors.newFixedThreadPool(20);

    public static void main(String[] args) {

        TimeEventService timeEventService = new TimeEventService();
        TimeRecordService timeRecordService = new TimeRecordService();
        TimeBundleService timeBundleService = new TimeBundleService();
        DBQueries.initialize(timeEventService);
        DBQueries.initialize(timeRecordService);
        DBQueries.initialize(timeBundleService);


        setup();

        TpsMain tpsMain = new TpsMain();
        LocalDate initialDate = LocalDate.of(2025, 1, 1);
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < 1; i++) {
            tpsMain.prePopulateTimeEvents(initialDate);
            tpsMain.prePopulateTimeRecords(initialDate);

            String json = tpsMain.prepareInputTimeEventsPayload(initialDate);

            Map<String, Object> requestPayload = new HashMap<>();
            requestPayload.put("timeObjectType", "TimeEvent");
            requestPayload.put("timeEvents", json);
            requestPayload.put("personId", "P001");
            String date = initialDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            requestPayload.put("startDate", date);
            handleIncomingPayload(requestPayload);
           // tasks.add(() -> handleIncomingPayload(requestPayload));
            initialDate = initialDate.plusDays(1);
        }


        tasks.forEach(executorService::submit);
        //TODO Initiate workflow

    }

    private void prePopulateTimeEvents(LocalDate localDate) {

        String personId = "P001";
        TimeTemplate timeTemplate = resources.stream()
                .filter(resource -> resource.getResourceId().equals(personId))
                .findFirst()
                .map(resource -> resource.getResourceDetail().getTimeTemplate())
                .orElse(null);

        if (timeTemplate != null) {
            TimeEvent clockIn1Event = new TimeEvent();
            clockIn1Event.setId("te001");
            String date = localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String clockIn1Timestamp = date + " 09:00:00.000";
            LocalDateTime clockIn1LocalDateTime = LocalDateTime.parse(clockIn1Timestamp, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            clockIn1Event.setTimestamp(Timestamp.valueOf(clockIn1LocalDateTime));
            clockIn1Event.setTimestampType("START");
            clockIn1Event.setPersonId(personId);
            clockIn1Event.setTimeTemplateId(timeTemplate.getTimeTemplateId());
            clockIn1Event.setStartDate(date);

            TimeEvent clockOut1 = new TimeEvent();
            clockOut1.setId("te002");
            String clockOut1Timestamp = date + " 12:00:00.000";
            clockOut1.setPersonId("P001");
            LocalDateTime clockOut1LocalDateTime = LocalDateTime.parse(clockOut1Timestamp, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            clockOut1.setTimestampType("STOP");
            clockOut1.setTimestamp(Timestamp.valueOf(clockOut1LocalDateTime));
            clockOut1.setPersonId(personId);
            clockOut1.setTimeTemplateId(timeTemplate.getTimeTemplateId());
            clockOut1.setStartDate(date);
            TimeObjectService<TimeObject> timeEventService = DBQueries.lookup("TimeEvent");
            timeEventService.save(List.of(clockIn1Event, clockOut1));
        }
    }

    private void prePopulateTimeRecords(LocalDate localDate) {

        TimeTemplate timeTemplate = resources.stream()
                .filter(resource -> resource.getResourceId().equals("P001"))
                .findFirst()
                .map(resource -> resource.getResourceDetail().getTimeTemplate())
                .orElse(null);
        TimeRecord timeRecord = new TimeRecord();
        timeRecord.setId("tr001");
        timeRecord.setPersonId("P001");
        timeRecord.setHours(3.0);
        timeRecord.setTimeTemplateId(timeTemplate.getTimeTemplateId());
        timeRecord.setStartDate(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(localDate));
        DBQueries.lookup("TimeRecord").save(List.of(timeRecord));

    }


    private String prepareInputTimeEventsPayload(LocalDate localDate) {
        String personId = "P001";

        TimeTemplate timeTemplate = resources.stream()
                .filter(resource -> resource.getResourceId().equals(personId))
                .findFirst()
                .map(resource -> resource.getResourceDetail().getTimeTemplate())
                .orElse(null);
        List<TimeEvent> timeEvents = new ArrayList<>();
        if (timeTemplate != null) {
            TimeEvent clockIn1Event = new TimeEvent();
            clockIn1Event.setId("te003");
            String date = localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String clockIn1Timestamp = date + " 13:00:00.000";
            LocalDateTime clockIn1LocalDateTime = LocalDateTime.parse(clockIn1Timestamp, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            clockIn1Event.setTimestamp(Timestamp.valueOf(clockIn1LocalDateTime));
            clockIn1Event.setTimestampType("START");
            clockIn1Event.setTimeTemplateId(timeTemplate.getTimeTemplateId());
            clockIn1Event.setPersonId(personId);
            clockIn1Event.setStartDate(date);
            TimeEvent clockOut1 = new TimeEvent();
            clockOut1.setId("te004");
            String clockOut1Timestamp = date + " 17:00:00.000";
            clockOut1.setPersonId(personId);
            LocalDateTime clockOut1LocalDateTime = LocalDateTime.parse(clockOut1Timestamp, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            clockOut1.setTimestampType("STOP");
            clockOut1.setTimestamp(Timestamp.valueOf(clockOut1LocalDateTime));
            clockOut1.setPersonId(personId);
            clockOut1.setTimeTemplateId(timeTemplate.getTimeTemplateId());
            clockOut1.setStartDate(date);
            timeEvents.add(clockIn1Event);
            timeEvents.add(clockOut1);
        }

        return ControllerUtils.gson.toJson(timeEvents);
    }

    private static void setup() {
        TimeTemplate timeTemplate = new TimeTemplate("TT001", "2021-01-01", "CICO", "TimeEvent", "TimeBundle");
        RuleDefn timeEventPairingRule = new TimeEventPairingRule("TimeEventPairingRule");
        RuleDefn timeRecordProcessingRule = new TimeRecordProcessingRule("TimeRecordProcessingRule");
        RuleDefn timeBundleProcessingRule = new TimeBundleProcessingRule("TimeBundleProcessingRule");
        TimeTemplateRule timeTemplateRule1 = new TimeTemplateRule(timeEventPairingRule, timeEventPairingRule.getRuleId(), "TIME_EVENT_PAIRING", 1);
        TimeTemplateRule timeTemplateRule2 = new TimeTemplateRule(timeRecordProcessingRule, timeRecordProcessingRule.getRuleId(), "TIME_RECORD_PROCESSING", 2);
        TimeTemplateRule timeTemplateRule3 = new TimeTemplateRule(timeBundleProcessingRule, timeBundleProcessingRule.getRuleId(), "TIME_BUNDLE", 3);
        timeTemplate.addTimeTemplateRule(timeTemplateRule1);
        timeTemplate.addTimeTemplateRule(timeTemplateRule2);
        timeTemplate.addTimeTemplateRule(timeTemplateRule3);
        TimeTemplateService timeTemplateService = TimeTemplateService.getInstance();
        timeTemplateService.addTimeTemplate(timeTemplate);
        ResourceDetail resourceDetail = new ResourceDetail("RD001", "P001", timeTemplate);
        Resource resource = new Resource("P001", resourceDetail);
        resources.add(resource);
    }

    private static void handleIncomingPayload(Map<String, Object> requestPayload) {
        String personId = (String) requestPayload.get("personId");
        String timeObjectType = (String) requestPayload.get("timeObjectType");
        resources.stream().filter(resource -> resource.getResourceId().equals(personId)).findFirst().ifPresent(resource -> {
            TimeTemplate timeTemplate = resource.getResourceDetail().getTimeTemplate();
            if (timeTemplate.getStartTimeObject().equals(timeObjectType)) {
                System.out.println(requestPayload);
                ProcessEngine processEngine = ProcessEngineProvider.getProcessEngine();
                Map<String, Object> context = new HashMap<>();
                context.put("input", requestPayload);
                context.put("operation", "save");
                context.put("timeObjectType", timeObjectType);
                processEngine.getRuntimeService().startProcessInstanceByKey("tps-flow-process", context);
               // processEngine.close();
            }
        });
    }
}


