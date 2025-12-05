package com.sap.tps.bo;

import com.sap.tps.service.TimeTemplateService;
import com.sap.tps.util.IdUtil;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * @author rjaywant
 *
 */
public class TimeEvent implements Serializable, TimeObject {

	private String id;
	private Timestamp timestamp;
    private String personId;
    private String timestampType;
    private String status;
    private String timeTemplateId;
    private transient TimeTemplate timeTemplate;
    private String startDate;

    private String timeRecordId;

	public TimeEvent() {
        this.id = IdUtil.generateId();
	}

	public TimeEvent(String id, Timestamp timestamp, String personId, String timestampType) {
		this.id = id;
		this.timestamp = timestamp;
        this.personId = personId;
        this.timestampType = timestampType;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Timestamp getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Timestamp timestamp) {
		this.timestamp = timestamp;
	}

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getTimestampType() {
        return timestampType;
    }

    public void setTimestampType(String timestampType) {
        this.timestampType = timestampType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTimeTemplateId() {
        return timeTemplateId;
    }

    public void setTimeTemplateId(String timeTemplateId) {
        this.timeTemplateId = timeTemplateId;
    }

    public TimeTemplate getTimeTemplate() {
        if (this.timeTemplate == null && this.timeTemplateId != null) {
            return this.timeTemplate = TimeTemplateService.getInstance().getTemplateById(this.timeTemplateId);
        }
        return timeTemplate;
    }

    public String getTimeRecordId() {
        return timeRecordId;
    }

    public void setTimeRecordId(String timeRecordId) {
        this.timeRecordId = timeRecordId;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }
}
