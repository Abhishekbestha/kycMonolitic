package com.kyc.model.telcomm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmailDetails {
    private String mailSenderName = "LankaPay Notification";
    private String mailSend;
    private LocalDateTime mailSendDate;
    private String mailBody;
    private String fromAddress;
    private List<String> toAddress;
    private String ccAddress;
    private String bccAddress;
    private String mailSubject;
    private String placeholder;
    private String password;
}
