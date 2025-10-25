package com.kyc.model.estamp;

import java.util.List;

public class EStampingSubResp {

    private List<Integer> DocumentIdList;
    private boolean Status;
    private String URL;

    public List<Integer> getDocumentIdList() {
        return DocumentIdList;
    }

    public void setDocumentIdList(List<Integer> DocumentIdList) {
        this.DocumentIdList = DocumentIdList;
    }

    public boolean isStatus() {
        return Status;
    }

    public void setStatus(boolean Status) {
        this.Status = Status;
    }

    public String getURL() {
        return URL;
    }

    public void setURL(String URL) {
        this.URL = URL;
    }
}
