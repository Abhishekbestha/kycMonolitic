package com.kyc.model.estamp;

import com.kyc.utils.enums.StampingType;
import lombok.Getter;

import java.util.List;

@Getter
public class InputBuilder {

    protected final StampingType stampingType;
    protected final String Name;
    protected final String EmailId;
    protected final boolean SuppressEstampPage;
    protected final String ReferenceNo;
    protected final boolean DonotSendCompletionMailToParticipants;
    protected final boolean DoNotNotifyCustomer;
    protected final String RedirectURL;
    protected final List<String> SignatoryEmailIds;
    protected final List<SignatureSetting> SignatureSettings;
    protected final List<DocumentDetail> lstDocumentDetails;
    protected final String eStampType;
    protected final String State;
    protected final int Denomination;
    protected final String pdfBase64;
    protected final EStampPayload eStampPayload;
    protected final int WorkflowId;
    protected final int Workflowtype;
    protected final int ParentDocumentId;

    public InputBuilder(BuilderClass builder) {
        this.stampingType = builder.stampingType;
        this.Name = builder.Name;
        this.EmailId = builder.EmailId;
        this.SuppressEstampPage = builder.SuppressEstampPage;
        this.ReferenceNo = builder.ReferenceNo;
        this.DonotSendCompletionMailToParticipants = builder.DonotSendCompletionMailToParticipants;
        this.DoNotNotifyCustomer = builder.DoNotNotifyCustomer;
        this.RedirectURL = builder.RedirectURL;
        this.SignatoryEmailIds = builder.SignatoryEmailIds;
        this.SignatureSettings = builder.SignatureSettings;
        this.lstDocumentDetails = builder.lstDocumentDetails;
        this.eStampType = builder.eStampType;
        this.State = builder.State;
        this.Denomination = builder.Denomination;
        this.pdfBase64 = builder.pdfBase64;
        this.eStampPayload = builder.eStampPayload;
        this.WorkflowId = builder.WorkflowId;
        this.Workflowtype = builder.Workflowtype;
        this.ParentDocumentId = builder.ParentDocumentId;
    }

}
