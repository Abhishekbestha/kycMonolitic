package com.kyc.model.estamp;

import com.kyc.utils.enums.StampingType;

import java.util.List;

public class BuilderClass {

    protected StampingType stampingType;
    protected String Name;
    protected String EmailId;
    protected boolean SuppressEstampPage;
    protected String ReferenceNo;
    protected boolean DonotSendCompletionMailToParticipants;
    protected boolean DoNotNotifyCustomer;
    protected String RedirectURL;
    protected List<String> SignatoryEmailIds;
    protected List<SignatureSetting> SignatureSettings;
    protected List<DocumentDetail> lstDocumentDetails;
    protected String eStampType;
    protected String State;
    protected int Denomination;
    protected String pdfBase64;
    protected EStampPayload eStampPayload;
    protected int WorkflowId;
    protected int Workflowtype;
    protected int ParentDocumentId;

    public InputBuilder build() {
        return new InputBuilder(this);
    }

    public BuilderClass setStampingType(StampingType stampingType) {
        this.stampingType = stampingType;
        return this;
    }

    public BuilderClass setName(String Name) {
        this.Name = Name;
        return this;
    }

    public BuilderClass setEmailId(String EmailId) {
        this.EmailId = EmailId;
        return this;
    }

    public BuilderClass setDonotSendCompletionMailToParticipants(boolean DonotSendCompletionMailToParticipants) {
        this.DonotSendCompletionMailToParticipants = DonotSendCompletionMailToParticipants;
        return this;
    }

    public BuilderClass setDoNotNotifyCustomer(boolean DoNotNotifyCustomer) {
        this.DoNotNotifyCustomer = DoNotNotifyCustomer;
        return this;
    }

    public BuilderClass setRedirectURL(String RedirectURL) {
        this.RedirectURL = RedirectURL;
        return this;
    }

    public BuilderClass setSignatoryEmailIds(List<String> SignatoryEmailIds) {
        this.SignatoryEmailIds = SignatoryEmailIds;
        return this;
    }

    public BuilderClass setSignatureSettings(List<SignatureSetting> SignatureSettings) {
        this.SignatureSettings = SignatureSettings;
        return this;
    }

    public BuilderClass setLstDocumentDetails(List<DocumentDetail> lstDocumentDetails) {
        this.lstDocumentDetails = lstDocumentDetails;
        return this;
    }

    public BuilderClass seteStampType(String eStampType) {
        this.eStampType = eStampType;
        return this;
    }

    public BuilderClass setState(String State) {
        this.State = State;
        return this;
    }

    public BuilderClass setDenomination(int Denomination) {
        this.Denomination = Denomination;
        return this;
    }

    public BuilderClass setPdfBase64(String pdfBase64) {
        this.pdfBase64 = pdfBase64;
        return this;
    }

    public BuilderClass seteStampPayload(EStampPayload eStampPayload) {
        this.eStampPayload = eStampPayload;
        return this;
    }

    public BuilderClass setSuppressEstampPage(boolean suppressEstampPage) {
        this.SuppressEstampPage = suppressEstampPage;
        return this;
    }

    public BuilderClass setReferenceNo(String referenceNo) {
        this.ReferenceNo = referenceNo;
        return this;
    }

    public BuilderClass setWorkflowId(int workflowId) {
        this.WorkflowId = workflowId;
        return this;
    }

    public BuilderClass setParentDocumentId(int parentDocumentId) {
        this.ParentDocumentId = parentDocumentId;
        return this;
    }

    public BuilderClass setWorkflowtype(int workflowtype) {
        this.Workflowtype = workflowtype;
        return this;
    }

}

