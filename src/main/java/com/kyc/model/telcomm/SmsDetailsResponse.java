package com.kyc.model.telcomm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SmsDetailsResponse {
    private int ID;
    private String TemplateID;
    private String SmsContent;
}
