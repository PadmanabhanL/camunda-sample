package com.sap.tps.bo;

import com.sap.tps.service.TimeTemplateService;
import com.sap.tps.util.IdUtil;

/**
 * @author rjaywant
 *
 */
public class TimeRecord implements TimeObject {
	private String id;
	private String startTimeEventId;
	private String endTimeEventId;
	private double hours;
    private String status;
    private String personId;

    private String startDate;

    private String timeTemplateId;

    private transient TimeTemplate timeTemplate;


	public TimeRecord() {
        this.id = IdUtil.generateId();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getStartTimeEventId() {
		return startTimeEventId;
	}

	public void setStartTimeEventId(String startTimeEventId) {
		this.startTimeEventId = startTimeEventId;
	}

	public String getEndTimeEventId() {
		return endTimeEventId;
	}

	public void setEndTimeEventId(String endTimeEventId) {
		this.endTimeEventId = endTimeEventId;
	}

	public double getHours() {
		return hours;
	}

	public void setHours(double hours) {
		this.hours = hours;
	}

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    @Override
    public String getTimeTemplateId() {
        return this.timeTemplateId;
    }

    public void setTimeTemplateId(String timeTemplateId) {
        this.timeTemplateId = timeTemplateId;
    }

    public TimeTemplate getTimeTemplate() {
        if (this.timeTemplate == null && this.timeTemplateId != null) {
            return this.timeTemplate = TimeTemplateService.getInstance().getTemplateById(this.timeTemplateId);
        }
        return this.timeTemplate;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }
}
