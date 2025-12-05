package com.sap.tps.rules;

import com.sap.tps.util.ControllerUtils;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimeEventPairingRule implements RuleDefn {

    private final String ruleId;

    public TimeEventPairingRule(String ruleId) {
        this.ruleId = ruleId;
    }

    @Override
    public String getRuleId() {
        return this.ruleId;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> params) {
        List<Map<String, Object>> timeEvents = ControllerUtils.gson.fromJson((String) params.get("timeEvents"), List.class);
        List<Map<String, Object>> timeRecordsMap = new ArrayList<>();

        String personId = (String) timeEvents.get(0).get("personId");
        String startDate = (String) timeEvents.get(0).get("startDate");

        for(int i = 0; i < timeEvents.size(); i++) {

            Map<String, Object> currentTimeEventMap = timeEvents.get(i);
            Map<String, Object> previousTimeEventMap = i == 0 ? null : timeEvents.get(i - 1);

            if (previousTimeEventMap == null) {
                continue;
            }

            if (((String) currentTimeEventMap.get("timestampType")).equalsIgnoreCase("STOP") && ((String) previousTimeEventMap.get("timestampType")).equalsIgnoreCase("START")) {
                timeRecordsMap.add(pairTimeEvents(previousTimeEventMap, currentTimeEventMap));
                currentTimeEventMap.put("status", "PAIRED");
                previousTimeEventMap.put("status", "PAIRED");
            }

        }
        Map<String, Object> ruleOutput = new HashMap<>();
        ruleOutput.put("timeObjectType", "TimeRecord");
        ruleOutput.put("timeRecords", timeRecordsMap);
        ruleOutput.put("personId", personId);
        ruleOutput.put("previousTimeObjectType", "TimeEvent");
        ruleOutput.put("previousTxnObjects", timeEvents);
        ruleOutput.put("startDate", startDate);
        System.out.println("Rule Output: " + ruleOutput);
        return Map.of("ruleOutput", ruleOutput);
    }

    private Map<String, Object> pairTimeEvents(Map<String, Object> clockIn, Map<String, Object> clockOut) {
        Timestamp startTimestamp = Timestamp.valueOf((String) clockIn.get("timestamp"));
        Timestamp endTimestamp = Timestamp.valueOf((String) clockOut.get("timestamp"));

        LocalDateTime endTime = endTimestamp.toLocalDateTime();
        LocalDateTime startTime = startTimestamp.toLocalDateTime();
        LocalDate date = startTime.toLocalDate();
        String dateString = DateTimeFormatter.ofPattern("yyyy-MM-dd").format(date);

        long hours = ChronoUnit.HOURS.between(startTime, endTime);


        return Map.of(
                "startTimeEventId", clockIn.get("id"),
                "endTimeEventId", clockOut.get("id"),
                "hours", hours,
                "status", "CREATED",
                "startDate", dateString,
                "personId", clockIn.get("personId"),
                "timeTemplateId", clockIn.get("timeTemplateId")
        );
    }
}
