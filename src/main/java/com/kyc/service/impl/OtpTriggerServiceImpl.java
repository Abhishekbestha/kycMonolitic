package com.kyc.service.impl;

import com.google.gson.Gson;
import com.kyc.model.api.WebResponse;
import com.kyc.model.kyc.InternalJson;
import com.kyc.model.telcomm.CommSmsDetails;
import com.kyc.model.telcomm.EmailDetails;
import com.kyc.model.telcomm.SmsDetails;
import com.kyc.model.telcomm.SmsDetailsResponse;
import com.kyc.service.integration.CommServer;
import com.kyc.service.integration.SmsServer;
import com.kyc.service.integration.SmtpServer;
import com.kyc.service.sql.CommonSql;
import com.kyc.service.sql.MassProperties;
import com.kyc.service.sql.OtpServicesSql;
import com.kyc.service.sql.SubscriberSql;
import com.kyc.utils.CodecUtils;
import com.kyc.utils.CommonUtils;
import com.kyc.utils.DateTimeUtils;
import com.kyc.utils.logs.LoggerFactory;
import com.kyc.validators.InputValidator;
import com.kyc.validators.ValidationResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OtpTriggerServiceImpl {

    public static ResponseEntity<?> sendSmsOTP(String json, HttpServletRequest httpServletRequest, LoggerFactory<?> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        try {
            Map<String, Object> data = gson.fromJson(json, Map.class);
            String txn = (String) data.getOrDefault("txn", "");
            String isdCode = (String) data.getOrDefault("isdCode", "00");
            String mobileNo = (String) data.getOrDefault("mobileNo", "");
            String username = (String) data.getOrDefault("username", "");

            if(!username.isBlank()){
                boolean checkUsername = SubscriberSql.isValidMobileUsername(mobileNo, username);
                if (!checkUsername) {
                    response.setStatus(false);
                    response.setMessage("Invalid combination of mobile number and username.");
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
            }

            // Validate Mobile Number
            ValidationResult mobileValidation = InputValidator.validateMobileNumber(mobileNo);
            if (!mobileValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(mobileValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Sanitize mobile number
            mobileNo = InputValidator.sanitizeMobileNumber(mobileNo);

            String transactionNumber = CodecUtils.AesDecrypt(txn, MassProperties.getConfigurations().getAES_KEY());
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(transactionNumber);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);

//            applicantInfoResponse = CommonSql.getValidateApplicantInfo(internalJson, Verification.MO);
//            if (applicantInfoResponse.getStatus() == 0) {
//                response.put("success", false);
//                response.put("message", applicantInfoResponse.getErrorMessage());
//                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
//            }

            /* GENERATE OTP */
            String Otp = CommonUtils.generateOTP();
            String otpValidTill = LocalDateTime.now().plusMinutes(10).format(DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm:ss a"));

            /* FETCH SMS DETAILS */
            StringBuilder smsBody = new StringBuilder();
            SmsDetailsResponse smsDetails;
            int smsID = 1;
            smsDetails = CommonSql.fetchSMSDetails(smsID);
            smsBody.append(smsDetails.getSmsContent());
            smsBody.replace(smsBody.indexOf("##MobileOtp##"), smsBody.indexOf("##MobileOtp##") + "##MobileOtp##".length(), Otp);
            smsBody.replace(smsBody.indexOf("##Purpose##"), smsBody.indexOf("##Purpose##") + "##Purpose##".length(), "OTP Verification");
            smsBody.replace(smsBody.indexOf("##CurrentTime##"), smsBody.indexOf("##CurrentTime##") + "##CurrentTime##".length(), otpValidTill);

            /* SEND SMS */
            MassProperties massProperties = MassProperties.getConfigurations();
            boolean commServerEnable = CommonUtils.safeParseBoolean(massProperties.getCOMM_SERVER_ENABLE());
            String sendSMS;
            if (commServerEnable) {
                CommSmsDetails commSmsDetails = new CommSmsDetails();
                commSmsDetails.setCommServerSendSmsURL(MassProperties.getConfigurations().getCOMMSERVER_SENDSMS_URL());
                if (isdCode.isEmpty() || isdCode.equals("91") || isdCode.equals("+91")) {
                    commSmsDetails.setCommServerSmsAccountID(MassProperties.getConfigurations().getCOMMSERVER_SMS_ACCOUNT_ID());
                } else {
                    commSmsDetails.setCommServerSmsAccountID(MassProperties.getConfigurations().getCOMMSERVER_SMS_ACCOUNT_ID_FOREIGN());
//                if (mobileNo.length() <= 10) {
//                    internalJson.getLankaPayKycDetails().setMobile("00" + mobileNo);
//                }
                }
                commSmsDetails.setCommServerSmsAppCode(MassProperties.getConfigurations().getCOMMSERVER_SMS_APPCODE());
                commSmsDetails.setCommServerSmsApplicationID(MassProperties.getConfigurations().getCOMMSERVER_SMS_APPLICATION_ID());
                commSmsDetails.setCommServerSmsAuthKey(MassProperties.getConfigurations().getCOMMSERVER_SMS_AUTHKEY());
                commSmsDetails.setCommServerSmsRequestVer(MassProperties.getConfigurations().getCOMMSERVER_SMS_REQUESTVER());
                commSmsDetails.setMobileNumber(isdCode + mobileNo);
//            commSmsDetails.setIsdCode(applicantInfo.getIsdCode());
                commSmsDetails.setPurpose("KYC authentication");
                commSmsDetails.setMessage(smsBody.toString());
                commSmsDetails.setTemplateID(smsDetails.getTemplateID());
                String blockMessage = OtpServicesSql.isBlockedResendOtps(txnId, mobileNo, "mobile");
                if (blockMessage != null) {
                    response.setStatus(false);
                    response.setMessage(blockMessage);
                    return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
                }
                sendSMS = CommServer.sendSms(commSmsDetails);
            } else {
                SmsDetails.Message msg = new SmsDetails.Message();
                msg.setClientRef(massProperties.getRICH_COMMUNICATION_SMS_CLIENT_REF());
                msg.setNumber(mobileNo);
                msg.setMask(massProperties.getRICH_COMMUNICATION_SMS_CLIENT_MASK());
                msg.setText(smsBody.toString());
                msg.setCampaignName(massProperties.getRICH_COMMUNICATION_SMS_CAMPAIGN_NAME());
                SmsDetails smsDetailsReq = new SmsDetails();
                smsDetailsReq.setMessages(List.of(msg));
                sendSMS = SmsServer.sendSms(smsDetailsReq);
            }

            /* STORE SMS DETAILS */
            if (sendSMS.equalsIgnoreCase("Success")) {
                String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
                OtpServicesSql.insertOtpDetails(txnId, mobileNo, "mobile", Otp, 0, otpValidTill, ipAddress);
                response.setStatus(true);
                Map<String, Object> fetchSubscriberDetails = CommonSql.fetchSubscriberDetails(subscriberId);
                String mobileNoFromDb = (String) fetchSubscriberDetails.getOrDefault("mobile", "");
                response.setMessage("OTP has been sent to your mobile " + CommonUtils.maskMobile(mobileNoFromDb) + " via SMS.");
            } else {
                log.debug("Error while sending SMS: " + sendSMS, "");
                response.setStatus(false);
                response.setMessage(sendSMS);
            }

        } catch (Exception e) {
            log.error("VerifyContactInfo/SendSmsOTP", "", e);
            response.setStatus(false);
            response.setErrorCode("ERR-028");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> sendEmailOTP(String json, HttpServletRequest httpServletRequest, LoggerFactory<?> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        try {
            Map<String, Object> data = gson.fromJson(json, Map.class);
            String txn = (String) data.getOrDefault("txn", "");
            String emailId = (String) data.getOrDefault("emailId", "");

            // Validate Email
            ValidationResult emailValidation = InputValidator.validateEmail(emailId);
            if (!emailValidation.isValid()) {
                response.setStatus(false);
                response.setMessage(emailValidation.getMessage());
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            // Sanitize email
            emailId = InputValidator.sanitizeEmail(emailId);

            String transactionNumber = CodecUtils.AesDecrypt(txn, MassProperties.getConfigurations().getAES_KEY());
            Map<String, Object> fetchBaseData = CommonSql.getBaseData(transactionNumber);
            int fetchBaseDataStatus = (int) fetchBaseData.getOrDefault("status", 0);
            if (fetchBaseDataStatus == 0) {
                response.setStatus(false);
                response.setMessage("Invalid session.");
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }
            int txnId = (int) fetchBaseData.getOrDefault("txnId", 0);
            int kycId = (int) fetchBaseData.getOrDefault("kycId", 0);
            int subscriberId = (int) fetchBaseData.getOrDefault("subscriberId", 0);

//            applicantInfoResponse = CommonSql.getValidateApplicantInfo(internalJson, Verification.EM);
//            if (applicantInfoResponse.getStatus() == 0) {
//                response.put("success", false);
//                response.put("message", applicantInfoResponse.getErrorMessage());
//                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
//            }

            /* GENERATE OTP */
            String Otp = CommonUtils.generateOTP();
            String otpValidTill = LocalDateTime.now().plusMinutes(10).format(DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm:ss a"));

            /* MANAGE EMAIL CONTENT */
            StringBuilder mailBody = new StringBuilder();
            mailBody.append(CommonUtils.loadHtmlTemplate("/mailcontent/OtpVerificationMail.html"));
            String mailBodyStr = mailBody.toString();
            mailBodyStr = mailBodyStr.replace("[Receiver]", "User");
            mailBodyStr = mailBodyStr.replace("[OTP]", Otp);
            mailBodyStr = mailBodyStr.replace("[Sender]", "LankaPay Team");
            mailBody = new StringBuilder(mailBodyStr);

            /* SEND EMAIL OTP */
//            CommEmailDetails commEmailDetails = new CommEmailDetails();
//            commEmailDetails.setEmailBody(mailBody.toString());
//            commEmailDetails.setEmailSubject("OTP Verification");
//            commEmailDetails.setOtp(Otp);
//            commEmailDetails.setToEmailId(emailId);
//            commEmailDetails.setCommServerEmailAppCode(MassProperties.getConfigurations().getCOMMSERVER_EMAIL_APPCODE());
//            commEmailDetails.setCommServerEmailApplicationID(Integer.parseInt(MassProperties.getConfigurations().getCOMMSERVER_EMAIL_APPLICATIONID()));
//            commEmailDetails.setCommServerEmailAuthKey(MassProperties.getConfigurations().getCOMMSERVER_EMAIL_AUTHKEY());
//            commEmailDetails.setCommServerEmailRequestVer(MassProperties.getConfigurations().getCOMMSERVER_EMAIL_REQUESTVER());
//            commEmailDetails.setCommServerSendEmailURL(MassProperties.getConfigurations().getCOMMSERVER_SENDEMAIL_URL());
//            commEmailDetails.setFromEmailId(MassProperties.getConfigurations().getCOMMSERVER_FROMEMAILID());
//            commEmailDetails.setFromName(MassProperties.getConfigurations().getCOMMSERVER_FROMEMAILNAME());
//            String sendEmail = CommServer.sendEmail(commEmailDetails);

            EmailDetails emailDetails = new EmailDetails();
            emailDetails.setMailBody(mailBody.toString());
            emailDetails.setMailSubject("OTP Verification");
            emailDetails.setToAddress(List.of(emailId));
            boolean sendEmail = SmtpServer.sendEmail(emailDetails);

            /* STORE SMS DETAILS */
            if (sendEmail) {
                String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
                OtpServicesSql.insertOtpDetails(txnId, emailId, "email", Otp, 0, otpValidTill, ipAddress);
                response.setStatus(true);
                response.setMessage("OTP has been sent to your email ID " + CommonUtils.maskEmail(emailId) + ".");
            } else {
                response.setStatus(false);
                response.setMessage("Unable to send mail");
            }
        } catch (Exception e) {
            log.error("VerifyContactInfo/SendEmailOTP", "", e);
            response.setStatus(false);
            response.setErrorCode("ERR-029");
            response.setMessage("Contact Admin Support");
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static void sendEmailLink(int txnId, int kycId, int subscriberId, String emailId, HttpServletRequest httpServletRequest, LoggerFactory<?> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        try {
            String otpValidTill = LocalDateTime.now().plusMinutes(10).format(DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm:ss a"));
            String verifyUrl = CommonUtils.generateEmailXParam(httpServletRequest, kycId + "~" + emailId + "~" + subscriberId, otpValidTill);

            /* MANAGE EMAIL CONTENT */
            StringBuilder mailBody = new StringBuilder();
            mailBody.append(CommonUtils.loadHtmlTemplate("/mailcontent/MailVerify.html"));
            String mailBodyStr = mailBody.toString();
            mailBodyStr = mailBodyStr.replace("[Receiver]", "User");
            mailBodyStr = mailBodyStr.replace("[Link]", verifyUrl);
            mailBodyStr = mailBodyStr.replace("[Sender]", "LankaPay Team");
            mailBody = new StringBuilder(mailBodyStr);

            /* SEND EMAIL OTP */
//            CommEmailDetails commEmailDetails = new CommEmailDetails();
//            commEmailDetails.setEmailBody(mailBody.toString());
//            commEmailDetails.setEmailSubject("OTP Verification");
//            commEmailDetails.setToEmailId(emailId);
//            commEmailDetails.setCommServerEmailAppCode(MassProperties.getConfigurations().getCOMMSERVER_EMAIL_APPCODE());
//            commEmailDetails.setCommServerEmailApplicationID(Integer.parseInt(MassProperties.getConfigurations().getCOMMSERVER_EMAIL_APPLICATIONID()));
//            commEmailDetails.setCommServerEmailAuthKey(MassProperties.getConfigurations().getCOMMSERVER_EMAIL_AUTHKEY());
//            commEmailDetails.setCommServerEmailRequestVer(MassProperties.getConfigurations().getCOMMSERVER_EMAIL_REQUESTVER());
//            commEmailDetails.setCommServerSendEmailURL(MassProperties.getConfigurations().getCOMMSERVER_SENDEMAIL_URL());
//            commEmailDetails.setFromEmailId(MassProperties.getConfigurations().getCOMMSERVER_FROMEMAILID());
//            commEmailDetails.setFromName(MassProperties.getConfigurations().getCOMMSERVER_FROMEMAILNAME());
//            String sendEmail = CommServer.sendEmail(commEmailDetails);

            EmailDetails emailDetails = new EmailDetails();
            emailDetails.setMailBody(mailBody.toString());
            emailDetails.setMailSubject("OTP Verification");
            emailDetails.setToAddress(List.of(emailId));
            boolean sendEmail = SmtpServer.sendEmail(emailDetails);

            /* STORE SMS DETAILS */
            if (sendEmail) {
                String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
                OtpServicesSql.insertOtpDetails(txnId, emailId, "email", "", 0, otpValidTill, ipAddress);
                response.setStatus(true);
                response.setMessage("Link has been sent to email ID " + CommonUtils.maskEmail(emailId) + ".");
            } else {
                response.setStatus(false);
                response.setMessage("Unable to send mail");
            }
        } catch (Exception e) {
            log.error("SendEmailLink", "", e);
            response.setStatus(false);
            response.setErrorCode("ERR-030");
            response.setMessage("Contact Admin Support");
        }
        ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

    public static ResponseEntity<?> handleEmailVerifyViaMail(String x, HttpServletRequest httpServletRequest, LoggerFactory<?> log) {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        Map<String, Object> additionalDetails = new HashMap<>();
        int kycId = 0, subscriberId = 0;
        String emailId;
        try {
            String urlDecodedStr = CodecUtils.urlDecodeIfEncoded(x);
            String base64DecodeStr = new String(Base64.getDecoder().decode(urlDecodedStr));
            String decryptValue = CodecUtils.AesDecrypt(base64DecodeStr, MassProperties.getConfigurations().getAES_KEY());
            assert decryptValue != null;
            decryptValue = new String(Base64.getDecoder().decode(decryptValue));
            String[] params = decryptValue.split("&");
            String data = params[0].split("=")[1];
            String emailValidTillStr = params[1].split("=")[1];

            String[] dataParams = data.split("~");
            kycId = Integer.parseInt(dataParams[0]);
            emailId = dataParams[1];

            String kycGetJson = CommonSql.getKycJson(kycId);
            InternalJson internalJson = gson.fromJson(kycGetJson, InternalJson.class);
            String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);

            // Validate timestamp
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm:ss a");
            LocalDateTime emailValidTill = LocalDateTime.parse(emailValidTillStr, formatter);
            LocalDateTime now = LocalDateTime.now();
            if (emailValidTill.isBefore(now.minusMinutes(10))) {
                response.setStatus(false);
                response.setMessage("Link has expired.");
                additionalDetails.put("email", emailId);
                response.getDetails().setAdditionalDetails(additionalDetails);
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            if (internalJson.getVerificationDetails().getEmail().getStatus() == 1) {
                response.setStatus(true);
                response.setMessage("Email is already verified.");
                additionalDetails.put("email", emailId);
                response.getDetails().setAdditionalDetails(additionalDetails);
                return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
            }

            internalJson.getVerificationDetails().getEmail().setStatus(1);
            internalJson.getVerificationDetails().getEmail().setIpAddress(ipAddress);
            internalJson.getVerificationDetails().getEmail().setValidatedTime(DateTimeUtils.getIstTimeStamp());

            response.setStatus(true);
            response.setMessage("Email verified.");
            additionalDetails.put("email", emailId);
            response.getDetails().setAdditionalDetails(additionalDetails);
            subscriberId = CommonSql.getSubscriberIdByKycId(kycId);
            SubscriberSql.updateSubscriberDetails(subscriberId, "email", emailId);
            CommonSql.setKycJson(kycId, gson.toJson(internalJson));
        } catch (Exception e) {
            response.setStatus(false);
            response.setErrorCode("ERR-031");
            response.setMessage("Contact Admin Support");
            log.error("Error in emailVerifyViaMail" + e.getMessage(), kycId, e);
        }
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_JSON).body(gson.toJson(response));
    }

}
