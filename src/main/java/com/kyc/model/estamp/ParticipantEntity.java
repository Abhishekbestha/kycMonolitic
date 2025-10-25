package com.kyc.model.estamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParticipantEntity {
    private String prtcptenttyId;
    private String fulnm;
    private String cntrprtycntnm;
    private String cntrprtyaddr;
    private String reltocntrct;
    private String emlid;
    private String cntrprtycntmobno;
    private String panno;
    private String ovdtype;
    private String ovdid;
    private String doi;
    private String lglcnstn;
    private String partytyp;
}
