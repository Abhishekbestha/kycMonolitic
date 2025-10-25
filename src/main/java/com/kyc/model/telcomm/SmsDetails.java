package com.kyc.model.telcomm;

import lombok.*;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SmsDetails {
    private List<Message> messages;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Message {
        private String clientRef;
        private String number;
        private String mask;
        private String text;
        private String campaignName;
    }
}
