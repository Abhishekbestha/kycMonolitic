package com.kyc.controller.web;

import com.kyc.core.config.PropertyInputs;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PageLoaders {

    private boolean isValidSession(HttpSession session) {
        return session == null || session.getAttribute("tokenToConsider") == null;
    }

    private boolean isErrorPage(String requestPath) {
        return requestPath.startsWith("/error-") ||
               requestPath.equals("/invalid-request") ||
               requestPath.equals("/contact-admin-page");
    }


    @RequestMapping("selfie-capture")
    public String getSelfieCapture(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "common-pages/selfie-capture";
    }

    @RequestMapping("liveness-selfie-capture")
    public String getLivenessSelfieCapture(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "common-pages/liveness-selfie-capture";
    }

    @RequestMapping("liveness-video-recording")
    public String getLivenessVideoRecording(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "common-pages/liveness-video-recording";
    }

    @RequestMapping("loading-page")
    public String getLoadingPage(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "common-pages/loading-page";
    }



    @RequestMapping(value = {"test", "/"})
    public String getTest(HttpServletRequest request, Model model) {
        HttpSession session = request.getSession(true);
        session.invalidate();
        return "common-pages/test-page";
    }

    @RequestMapping("index")
    public String getIndex(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        String tokenToConsider = (String) session.getAttribute("tokenToConsider");
        if(tokenToConsider == null || tokenToConsider.isBlank()){
            session.invalidate();
        }
        return "common-pages/index";
    }

    @RequestMapping("lankapay-contact-verify")
    public String getContactVerify(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "common-pages/lankapay-contact-verify";
    }

    @RequestMapping("success")
    public String getSuccess(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "common-pages/success";
    }

    @RequestMapping("email-verification")
    public String getEmailVerified(HttpServletRequest request) {
        return "common-pages/email-verified";
    }



    @RequestMapping("ind-applicant-information")
    public String getAppInfo(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "individual/ind-applicant-information";
    }

    @RequestMapping("ind-applicant-docs")
    public String getApplicantDocs(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "individual/ind-applicant-docs";
    }

    @RequestMapping("ind-video-recording")
    public String getVideoRecordingInd(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "individual/ind-video-recording";
    }

    @RequestMapping("ind-pin-generation")
    public String getPinGeneration(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "individual/ind-pin-generation";
    }

    @RequestMapping("ind-consent-check")
    public String getConsentCheckInd(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "individual/ind-consent-check";
    }



    @RequestMapping("org-selection")
    public String getOrgSelection(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-selection";
    }

    @RequestMapping("org-enroll")
    public String getOrgEnroll(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-enroll";
    }

    @RequestMapping("org-docs")
    public String getOrgDocs(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-docs";
    }

    @RequestMapping("org-mandate")
    public String getOrgMandate(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-mandate";
    }

    @RequestMapping("org-terms-conditions")
    public String getOrgTermsConditions(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-terms-conditions";
    }

    @RequestMapping("org-auth-signatory-enroll")
    public String getOrgAuthSignatoryEnroll(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-auth-signatory-enroll";
    }

    @RequestMapping("org-video-recording")
    public String getVideoRecordingOrg(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-video-recording";
    }

    @RequestMapping("lankapay-org-auth-signatory-preview")
    public String getOrgAuthSignatoryPreview(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-auth-signatory-preview";
    }

    @RequestMapping("org-auth-signatory-docs")
    public String getAuthSignatoryDocs(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-auth-signatory-docs";
    }

    @RequestMapping("org-auth-signatory-proof-doc")
    public String getProofOfAuthSignatory(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-auth-signatory-proof-doc";
    }

    @RequestMapping("org-auth-signatory-pin-generation")
    public String getOrgAuthPinGeneration(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-auth-signatory-pin-generation";
    }

    @RequestMapping("org-consent-check")
    public String getConsentCheckOrg(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "organization/org-consent-check";
    }



    @RequestMapping("existing-org-applicant-info")
    public String getExistingApplicantInfo(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-applicant/existing-org-applicant-info";
    }

    @RequestMapping("existing-org-applicant-docs")
    public String getExistingApplicantDocs(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-applicant/existing-org-applicant-docs";
    }

    @RequestMapping("existing-org-applicant-video-recording")
    public String getExistingApplicantVideoRecording(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-applicant/existing-org-applicant-video-recording";
    }

    @RequestMapping("existing-org-applicant-pin-generation")
    public String getExistingApplicantPinGeneration(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-applicant/existing-org-applicant-pin-generation";
    }

    @RequestMapping("existing-org-applicant-consent-check")
    public String getConsentCheckExistingOrgApplicant(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-applicant/existing-org-applicant-consent-check";
    }



    @RequestMapping("existing-org-auth-signatory-enroll")
    public String getExistingAuthSignatoryEnroll(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-auth-signatory/existing-org-auth-signatory-enroll";
    }

    @RequestMapping("existing-org-authsignatory-doc-proof")
    public String getExistingAuthSignatoryDocProof(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-auth-signatory/existing-org-authsignatory-doc-proof";
    }

    @RequestMapping("existing-org-auth-sig-proof-docs")
    public String getExistingAuthSignatoryProofDocs(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-auth-signatory/existing-org-auth-sig-proof-docs";
    }

    @RequestMapping("existing-org-video-recording")
    public String getExistingVideoRecording(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-auth-signatory/existing-org-video-recording";
    }

    @RequestMapping("existing-org-auth-sig-pin-generation")
    public String getExistingAuthSigPinGeneration(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-auth-signatory/existing-org-auth-sig-pin-generation";
    }

    @RequestMapping("existing-org-auth-consent-check")
    public String getConsentCheckExistingOrgAuth(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "existing-org-auth-signatory/existing-org-auth-consent-check";
    }



    @RequestMapping("track-application")
    public String getTrackApplication(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "track-status/track-application";
    }



    @RequestMapping("reset-pin")
    public String resetPin(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "user-credentials/reset-pin";
    }

    @RequestMapping("pin-reset-success")
    public String pinResetSuccess(HttpServletRequest request) {
        if (isValidSession(request.getSession(false))) {
            return "error-pages/contact-admin-page";
        }
        return "user-credentials/pin-reset-success";
    }



    @RequestMapping("contact-admin-page")
    public String getContactAdmin() {
        return "error-pages/contact-admin-page";
    }

    @RequestMapping("invalid-request")
    public String InvalidRequest() {
        return "error-pages/invalid-request";
    }

    @RequestMapping("error-400")
    public String getError400() {
        return "error-pages/error-400";
    }

    @RequestMapping("error-401")
    public String getError401() {
        return "error-pages/error-401";
    }

    @RequestMapping("error-402")
    public String getError402() {
        return "error-pages/error-402";
    }

    @RequestMapping("error-403")
    public String getError403() {
        return "error-pages/error-403";
    }

    @RequestMapping("error-404")
    public String getError404() {
        return "error-pages/error-404";
    }

    @RequestMapping("error-405")
    public String getError405() {
        return "error-pages/error-405";
    }

    @RequestMapping("error-406")
    public String getError406() {
        return "error-pages/error-406";
    }

    @RequestMapping("error-407")
    public String getError407() {
        return "error-pages/error-407";
    }

    @RequestMapping("error-408")
    public String getError408() {
        return "error-pages/error-408";
    }

    @RequestMapping("error-409")
    public String getError409() {
        return "error-pages/error-409";
    }

    @RequestMapping("error-410")
    public String getError410() {
        return "error-pages/error-410";
    }

    @RequestMapping("error-411")
    public String getError411() {
        return "error-pages/error-411";
    }

    @RequestMapping("error-412")
    public String getError412() {
        return "error-pages/error-412";
    }

    @RequestMapping("error-413")
    public String getError413() {
        return "error-pages/error-413";
    }

    @RequestMapping("error-414")
    public String getError414() {
        return "error-pages/error-414";
    }

    @RequestMapping("error-415")
    public String getError415() {
        return "error-pages/error-415";
    }

    @RequestMapping("error-416")
    public String getError416() {
        return "error-pages/error-416";
    }

    @RequestMapping("error-417")
    public String getError417() {
        return "error-pages/error-417";
    }

    @RequestMapping("error-426")
    public String getError426() {
        return "error-pages/error-426";
    }

    @RequestMapping("error-429")
    public String getError429() {
        return "error-pages/error-429";
    }

    @RequestMapping("error-431")
    public String getError431() {
        return "error-pages/error-431";
    }

    @RequestMapping("error-500")
    public String getError500() {
        return "error-pages/error-500";
    }

    @RequestMapping("error-501")
    public String getError501() {
        return "error-pages/error-501";
    }

    @RequestMapping("error-502")
    public String getError502() {
        return "error-pages/error-502";
    }

    @RequestMapping("error-503")
    public String getError503() {
        return "error-pages/error-503";
    }

    @RequestMapping("error-504")
    public String getError504() {
        return "error-pages/error-504";
    }

    @RequestMapping("error-505")
    public String getError505() {
        return "error-pages/error-505";
    }

    @RequestMapping("error-511")
    public String getError511() {
        return "error-pages/error-511";
    }

}