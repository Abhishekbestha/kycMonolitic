package com.kyc.model.estamp;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
public class DocumentDetail {
    private int TemplateId;
    private String DocumentName;
    private String FileData;
    private List<ControlDetail> ControlDetails;
}
