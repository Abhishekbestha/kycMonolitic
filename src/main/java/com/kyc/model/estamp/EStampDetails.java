package com.kyc.model.estamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EStampDetails {
    private String firstparty;
    private String secondparty;
    private String stampDutyAmount;
    private String considerationPrice;
    private String descriptionofDocument;
    private String stampdutyPaidby;
    private String articleCode;

    public EStampDetails(String firstparty, String secondparty, String stampDutyAmount, String considerationPrice, String descriptionofDocument, String articleCode) {
        this.firstparty = firstparty;
        this.secondparty = secondparty;
        this.stampDutyAmount = stampDutyAmount;
        this.considerationPrice = considerationPrice;
        this.descriptionofDocument = descriptionofDocument;
        this.articleCode = articleCode;
    }
}
