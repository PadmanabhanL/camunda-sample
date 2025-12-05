package com.sap.tps.bo;

public class Resource {
    private String resourceId;
    private ResourceDetail resourceDetail;

    public Resource() {
    }

    public Resource(String resourceId, ResourceDetail resourceDetail) {
        this.resourceId = resourceId;
        this.resourceDetail = resourceDetail;
    }

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public ResourceDetail getResourceDetail() {
        return resourceDetail;
    }

    public void setResourceDetail(ResourceDetail resourceDetail) {
        this.resourceDetail = resourceDetail;
    }

}
