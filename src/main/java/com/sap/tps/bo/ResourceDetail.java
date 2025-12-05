package com.sap.tps.bo;

public class ResourceDetail {
    private String resourceDetailId;
    private String resourceId;
    private TimeTemplate timeTemplate;

    public ResourceDetail() {
    }

    public ResourceDetail(String resourceDetailId, String resourceId, TimeTemplate timeTemplate) {
        this.resourceDetailId = resourceDetailId;
        this.resourceId = resourceId;
        this.timeTemplate = timeTemplate;
    }

    public String getResourceDetailId() {
        return resourceDetailId;
    }

    public void setResourceDetailId(String resourceDetailId) {
        this.resourceDetailId = resourceDetailId;
    }

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public TimeTemplate getTimeTemplate() {
        return timeTemplate;
    }

    public void setTimeTemplate(TimeTemplate timeTemplate) {
        this.timeTemplate = timeTemplate;
    }

}