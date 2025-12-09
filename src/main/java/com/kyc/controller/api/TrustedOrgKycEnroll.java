package com.kyc.controller.api;

import com.google.gson.Gson;
import com.kyc.core.config.ApiErrorProperties;
import com.kyc.core.config.AppProperties;
import com.kyc.core.logs.Logger;
import com.kyc.core.logs.LoggerFactory;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.kyc.core.utils.DateTimeUtils;
import com.kyc.model.api.TrustedOrgKycEnrollReq;
import com.kyc.model.api.TrustedOrgKycEnrollResp;
import com.kyc.model.kyc.InternalJson;
import com.kyc.model.telcomm.EmailDetails;
import com.kyc.service.impl.CommonImpl;
import com.kyc.service.integration.DigitalSigning;
import com.kyc.service.integration.SmtpServer;
import com.kyc.service.integration.XmlSigner;
import com.kyc.service.sql.CommonSql;
import com.kyc.service.sql.OrganizationSql;
import com.kyc.service.sql.SubscriberSql;
import com.kyc.service.sql.TrustedOrgKycSql;
import com.kyc.validators.InputValidator;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.nio.file.Files;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

@RestController
public class TrustedOrgKycEnroll {

    private static final Logger<Class<?>> log = new LoggerFactory<>(TrustedOrgKycEnroll.class);

    @PostMapping(value = "/api/trustedOrgKycEnroll", consumes = MediaType.APPLICATION_XML_VALUE, produces = MediaType.APPLICATION_XML_VALUE)
    public static ResponseEntity<?> enrollKycXml(@RequestBody String request, HttpServletRequest httpServletRequest) {
        TrustedOrgKycEnrollReq requestData = null;
        TrustedOrgKycEnrollResp response = new TrustedOrgKycEnrollResp();

        try {
            if (request == null || request.isEmpty()) {
                log.error("Request is empty", "", new ApiErrorProperties("API-001"));
                throw new ApiErrorProperties("API-001");
            }

            request = CodecUtils.urlDecodeIfEncoded(request);
            requestData = CodecUtils.unmarshalXml(request, TrustedOrgKycEnrollReq.class);
            log.debug("Received KYC Enrollment Request: " + request, "");
            if (requestData == null) {
                log.error("Request data is null or incomplete", "", new ApiErrorProperties("API-002"));
                throw new ApiErrorProperties("API-002");
            }

            InputValidator.validateBankKYCRequest(requestData);
            TrustedOrgKycEnrollResp resp = processKycEnrollment(requestData, request, httpServletRequest);

            String xmlResponse = CodecUtils.marshalXml(resp);
            String signedXML;
            try {
                String pfx = AppProperties.masProps().getBASE_PATH_KYC() + File.separator + "contents" + File.separator + "certificates" + File.separator + AppProperties.masProps().getCOMMON_PFX();
                String alias = AppProperties.masProps().getCOMMON_PFX_ALIAS();
                String password = AppProperties.masProps().getCOMMON_PFX_PWD();
                char[] ch = new char[password.length()];
                for (int i = 0; i < password.length(); i++) {
                    ch[i] = password.charAt(i);
                }
                XmlSigner xs = new XmlSigner(pfx, ch, alias);
                signedXML = xs.signXML(xmlResponse, true);
                log.debug("Signed XML Response: " + signedXML, "");
            } catch (Exception e) {
                log.error("Error signing the XML response", "", e);
                throw new ApiErrorProperties("API-027", "Failed to sign XML response: " + e.getMessage());
            }
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_XML).body(signedXML);

        } catch (ApiErrorProperties e) {
            response.setTxn(requestData != null ? requestData.getTxn() : "");
            response.setTs(DateTimeUtils.getIstTimeStamp());
            response.setVer("1.0");
            response.setStatus("0");
            response.setErrorCode(e.getErrorCode());
            response.setErrorMessage(e.getErrorMessage());
            log.error("API Error: " + e.getErrorMessage(), "", e);
            String xmlResponse = CodecUtils.marshalXml(response);
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_XML).body(xmlResponse);

        } catch (Exception e) {
            ApiErrorProperties error = new ApiErrorProperties("API-999", "Unknown error: " + e.getMessage());
            response.setTxn(requestData != null ? requestData.getTxn() : "");
            response.setTs(DateTimeUtils.getIstTimeStamp());
            response.setVer("1.0");
            response.setStatus("0");
            response.setErrorCode(error.getErrorCode());
            response.setErrorMessage(error.getErrorMessage());
            log.error("Unexpected error in KYC enrollment", "", e);
            java.util.logging.Logger.getLogger(TrustedOrgKycEnroll.class.getName()).log(Level.SEVERE, null, e);
            String xmlResponse = CodecUtils.marshalXml(response);
            return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.APPLICATION_XML).body(xmlResponse);
        }
    }

    private static TrustedOrgKycEnrollResp processKycEnrollment(TrustedOrgKycEnrollReq requestData, String requestXML, HttpServletRequest httpServletRequest) throws ApiErrorProperties {
        TrustedOrgKycEnrollResp response = new TrustedOrgKycEnrollResp();

        String ipAddress = CommonUtils.getClientIpAddr(httpServletRequest);
        Gson gson = new Gson();
        InternalJson internalJson = new InternalJson();
        try {
            String txn = requestData.getTxn();
            String ts = DateTimeUtils.getIstTimeStamp();
            Map<String, Object> fetchOrgDetails = OrganizationSql.fetchOrgDetailsWithName(requestData.getKycInfo().getOrgName());
            int orgStatus = (int) fetchOrgDetails.getOrDefault("organizationStatus", 0);
            String orgStatusMsg = (String) fetchOrgDetails.getOrDefault("orgStatusMsg", "");
            if (orgStatus == 0 || orgStatus == 1 || orgStatus == 3) { // Organization Pending or organization Rejected
                response.setTxn(txn);
                response.setTs(ts);
                response.setVer("1.0");
                response.setStatus("0");
                response.setErrorCode("");
                response.setErrorMessage(orgStatusMsg);
                return response;
            }
            int orgId = (int) fetchOrgDetails.getOrDefault("orgId", 0);
            if (orgId == 0) {
                ApiErrorProperties error = new ApiErrorProperties("API-019");
                response.setTxn(txn);
                response.setTs(ts);
                response.setVer("1.0");
                response.setStatus("0");
                response.setErrorCode(error.getErrorCode());
                response.setErrorMessage(error.getErrorMessage());
                return response;
            }
            String certPath = TrustedOrgKycSql.getCertPathByOrgId(orgId);
            String decodeCertPath = CodecUtils.AesDecrypt(certPath, AppProperties.masProps().getAES_KEY());
            if (certPath == null || certPath.isEmpty() || decodeCertPath == null || decodeCertPath.isEmpty()) {
                ApiErrorProperties error = new ApiErrorProperties("API-020");
                response.setTxn(txn);
                response.setTs(ts);
                response.setVer("1.0");
                response.setStatus("0");
                response.setErrorCode(error.getErrorCode());
                response.setErrorMessage(error.getErrorMessage());
                return response;
            }

            byte[] publicKey = Files.readAllBytes(new File(decodeCertPath).toPath());
            Certificate resultKey = DigitalSigning.getCertificateFromPublicKey(publicKey);
            PublicKey pk = resultKey.getPublicKey();
            boolean verifies = DigitalSigning.validateXmlSignature(requestXML, pk);
            if (!verifies) {
                ApiErrorProperties error = new ApiErrorProperties("API-021");
                response.setTxn(txn);
                response.setTs(ts);
                response.setVer("1.0");
                response.setStatus("0");
                response.setErrorCode(error.getErrorCode());
                response.setErrorMessage(error.getErrorMessage());
                return response;
            }

            Map<String, Object> verifyTxn = TrustedOrgKycSql.transactionRecordEntry(requestData.getTxn(), requestData.getClientCode(), ipAddress);
            int txnId = verifyTxn.containsKey("txnId") ? (int) verifyTxn.get("txnId") : 0;
            boolean transactionStatus = (boolean) verifyTxn.get("status");
            if (transactionStatus) {
                String txnref = CodecUtils.AesEncrypt(txn + "|" + ts, AppProperties.masProps().getAES_KEY());
                TrustedOrgKycSql.insertTxnConfig(requestData, txnId, ipAddress);
            } else {
                String errorMessage = (String) verifyTxn.get("message");
                throw new ApiErrorProperties("API-022", "Transaction verification failed: " + errorMessage);
            }

            Map<String, Object> mobileNoCheck = SubscriberSql.checkSubscriberEnrolmentState(requestData.getKycInfo().getMobile(), String.valueOf(orgId), "2", "2");
            String subscriberId = (String) mobileNoCheck.getOrDefault("subscriber_id", "0");
            String kycId = (String) mobileNoCheck.getOrDefault("kyc_id", "0");
            String kycStatus = (String) mobileNoCheck.getOrDefault("kyc_status", "0");
            String txnIdForCurrentStep = (String) mobileNoCheck.getOrDefault("txn_id", "0");
            String eligibleToEnroll = (String) mobileNoCheck.getOrDefault("continue_enrollment", "0");
            String subscriberTxn = (String) mobileNoCheck.getOrDefault("transaction_number", "0");
            String kycStatusValue = (String) mobileNoCheck.getOrDefault("statusname", "");
            String kycEnrolmentState = (String) mobileNoCheck.getOrDefault("enrollment_state", "");
            String kycApplicationNo = (String) mobileNoCheck.getOrDefault("application_no", "");
            String kycUsername = (String) mobileNoCheck.getOrDefault("username", "");

            if (kycStatus.equalsIgnoreCase("2") && eligibleToEnroll.equalsIgnoreCase("0")) {
                response.setTxn(txn);
                response.setTs(ts);
                response.setVer("1.0");
                response.setStatus("2");
                response.setErrorCode("");
                response.setErrorMessage("");
                TrustedOrgKycEnrollResp.EnrollmentInfo enrollmentInfo = new TrustedOrgKycEnrollResp.EnrollmentInfo();
                enrollmentInfo.setApplicationNo(kycApplicationNo);
                enrollmentInfo.setKycStatus(kycStatusValue);

                Map<String, Object> callApi = CommonImpl.generateTxnrefViaApi(httpServletRequest, "a92ce30c", "", "");
                boolean apiStatus = (boolean) callApi.getOrDefault("status", false);
                if (!apiStatus) {
                    String apiMessage = (String) callApi.getOrDefault("message", "");
                    ApiErrorProperties error = new ApiErrorProperties("API-023", "API call failed: " + apiMessage);
                    response.setTxn(txn);
                    response.setTs(ts);
                    response.setVer("1.0");
                    response.setStatus("0");
                    response.setErrorCode(error.getErrorCode());
                    response.setErrorMessage(error.getErrorMessage());
                    return response;
                }
                String txnref = AppProperties.masProps().getBASE_URL_KYC() + callApi.getOrDefault("txnref", "");
                enrollmentInfo.setMessage(txnref);
                response.setEnrollmentInfo(enrollmentInfo);

                StringBuilder mailBody = new StringBuilder();
                mailBody.append(CommonUtils.loadHtmlTemplate("/mailcontent/KycCompletedNotify.html"));
                String mailBodyStr = mailBody.toString();
                mailBodyStr = mailBodyStr.replace("[User]", "user");
                mailBodyStr = mailBodyStr.replace("[Link]", txnref);
                mailBodyStr = mailBodyStr.replace("[Sender]", "LankaPay Team");
                mailBody = new StringBuilder(mailBodyStr);
                EmailDetails emailDetails = new EmailDetails();
                emailDetails.setMailBody(mailBody.toString());
                emailDetails.setMailSubject("Track Kyc Application");
                emailDetails.setToAddress(List.of(requestData.getKycInfo().getEmail()));
                SmtpServer.sendEmail(emailDetails);
                return response;
            } else if (eligibleToEnroll.equalsIgnoreCase("0")) {
                response.setTxn(txn);
                response.setTs(ts);
                response.setVer("1.0");
                response.setStatus("2");
                response.setErrorCode("");
                response.setErrorMessage(kycStatusValue);
                TrustedOrgKycEnrollResp.EnrollmentInfo enrollmentInfo = new TrustedOrgKycEnrollResp.EnrollmentInfo();
                enrollmentInfo.setApplicationNo(kycApplicationNo);
                enrollmentInfo.setKycStatus(kycStatusValue);
                enrollmentInfo.setUsername(kycUsername);
                enrollmentInfo.setMessage("");
                response.setEnrollmentInfo(enrollmentInfo);
                return response;
            } else {
                int totalCountForMobile = TrustedOrgKycSql.usernameCountByMobile(requestData.getKycInfo().getMobile()) + 1;
                String generatedUsername = requestData.getKycInfo().getMobile() + "USER" + totalCountForMobile;
                // Use provided ISD code or default to LankaPay ISD code (+94)
                String isdCode = requestData.getKycInfo().getIsdCode();
                if (isdCode == null || isdCode.isBlank()) {
                    isdCode = "+94";
                }
                long saveAndGetKycId = SubscriberSql.saveSubscriber(txnId, 2, gson.toJson(internalJson), requestData.getKycInfo().getName(), requestData.getKycInfo().getEmail(), requestData.getKycInfo().getMobile(), isdCode, "", requestData.getKycInfo().getNic(), 2, 2, orgId);
                if (saveAndGetKycId == 0) {
                    ApiErrorProperties error = new ApiErrorProperties("API-024");
                    response.setTxn(txn);
                    response.setTs(ts);
                    response.setVer("1.0");
                    response.setStatus("0");
                    response.setErrorCode(error.getErrorCode());
                    response.setErrorMessage(error.getErrorMessage());
                    return response;
                }
                kycId = String.valueOf(CommonUtils.safeParseLongToInt(saveAndGetKycId));
                Map<String, Object> getSubscriberDetails = SubscriberSql.getSubscriberWithKyc(CommonUtils.safeParseInt(kycId));
                kycApplicationNo = (String) getSubscriberDetails.getOrDefault("application_no", "");
                subscriberId = (String) getSubscriberDetails.getOrDefault("subscriber_id", "0");
                internalJson.getKycDetails().getOrganizationApplicantDetails().setName(requestData.getKycInfo().getName());
                internalJson.getKycDetails().getOrganizationApplicantDetails().setGender(requestData.getKycInfo().getGender());
                internalJson.getKycDetails().getOrganizationApplicantDetails().setDateOfBirth(requestData.getKycInfo().getDateOfBirth());
                internalJson.getKycDetails().getOrganizationApplicantDetails().setNic(requestData.getKycInfo().getNic());
                internalJson.getKycDetails().getOrganizationApplicantDetails().setAccountNumber(requestData.getKycInfo().getAccountNumber());
                internalJson.getKycDetails().getOrganizationApplicantDetails().setBankCode(requestData.getKycInfo().getBankCode());
                internalJson.getKycDetails().getOrganizationApplicantDetails().setAddressLine1(requestData.getKycInfo().getAddress());
                internalJson.getKycDetails().getOrganizationApplicantDetails().setCountry(requestData.getKycInfo().getCountry());
                internalJson.getKycDetails().getOrganizationApplicantDetails().setProvince(requestData.getKycInfo().getProvince());
                internalJson.getKycDetails().getOrganizationApplicantDetails().setPostalCode(requestData.getKycInfo().getPostalCode());
                internalJson.getVerificationDetails().getDocument().setStatus(1);
                internalJson.getVerificationDetails().getEmail().setStatus(1);
                internalJson.getVerificationDetails().getMobile().setStatus(1);
                internalJson.getVerificationDetails().getVideo().setStatus(1);
                CommonSql.setKycJson(CommonUtils.safeParseLongToInt(saveAndGetKycId), gson.toJson(internalJson));
                CommonSql.updateKycStatus(CommonUtils.safeParseInt(kycId), 12, ipAddress);
//                SubscriberSql.updateSubscriberKycStatusHistory(CommonUtils.safeParseInt(kycId), 12, "Auto Approved", ipAddress);
                SubscriberSql.updateSubscriberDetails(CommonUtils.safeParseInt(subscriberId), "username", generatedUsername);
                kycStatusValue = CommonSql.fetchKycStatus(CommonUtils.safeParseInt(kycId));

                response.setTxn(txn);
                response.setTs(ts);
                response.setVer(requestData.getVer() != null ? requestData.getVer() : "1.0");
                response.setStatus("1");
                response.setErrorCode("");
                response.setErrorMessage("");
                TrustedOrgKycEnrollResp.EnrollmentInfo enrollmentInfo = new TrustedOrgKycEnrollResp.EnrollmentInfo();
                enrollmentInfo.setApplicationNo(kycApplicationNo);
                enrollmentInfo.setKycStatus(kycStatusValue);
                Map<String, Object> callApi = CommonImpl.generateTxnrefViaApi(httpServletRequest, "51aa13d8", generatedUsername, requestData.getKycInfo().getMobile());
                boolean apiStatus = (boolean) callApi.getOrDefault("status", false);
                if (!apiStatus) {
                    String apiMessage = (String) callApi.getOrDefault("message", "");
                    ApiErrorProperties error = new ApiErrorProperties("API-025", "Enrollment process failed: " + apiMessage);
                    response.setTxn(txn);
                    response.setTs(ts);
                    response.setVer("1.0");
                    response.setStatus("0");
                    response.setErrorCode(error.getErrorCode());
                    response.setErrorMessage(error.getErrorMessage());
                    return response;
                }
                String txnref = AppProperties.masProps().getBASE_URL_KYC() + callApi.getOrDefault("txnref", "");
                enrollmentInfo.setMessage(txnref);
                enrollmentInfo.setUsername(generatedUsername);
                response.setEnrollmentInfo(enrollmentInfo);

                StringBuilder mailBody = new StringBuilder();
                mailBody.append(CommonUtils.loadHtmlTemplate("/mailcontent/ResetPin.html"));
                String mailBodyStr = mailBody.toString();
                mailBodyStr = mailBodyStr.replace("[User]", "user");
                mailBodyStr = mailBodyStr.replace("[USERNAME]", generatedUsername);
                mailBodyStr = mailBodyStr.replace("[Link]", txnref);
                mailBodyStr = mailBodyStr.replace("[Sender]", "LankaPay Team");
                mailBody = new StringBuilder(mailBodyStr);
                EmailDetails emailDetails = new EmailDetails();
                emailDetails.setMailBody(mailBody.toString());
                emailDetails.setMailSubject("Action Required: Set Your LankaPay KYC Account PIN");
                emailDetails.setToAddress(List.of(requestData.getKycInfo().getEmail()));
                SmtpServer.sendEmail(emailDetails);
                return response;
            }
        } catch (Exception e) {
            log.error("Error processing KYC enrollment", "", e);
            throw new ApiErrorProperties("API-026", "Failed to process KYC enrollment: " + e.getMessage());
        }
    }

}
