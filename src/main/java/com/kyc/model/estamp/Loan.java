package com.kyc.model.estamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Loan {
    private String loanno;
    private String snctnno;
    private String regType;
    private String signFlag;
    private String estampFlag;
    private String f2f;
    private String state;
    private String scrtydtls;
    private List<EStampDetails> estampdtls;
    private List<ParticipantEntity> prtcptentty;
    private loandtls loandtls;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class loandtls {
        private String dtofsnctn;
        private String emiamt;
        private String rtofint;
        private String snctnamt;
        private String tenure;
        private String ntrofcrdt;
        private String isacctclosed;
        private String fundtyp;
        private String currofsanc;
        private String crdtsubtyp;
        private String fcltynm;
    }
}
