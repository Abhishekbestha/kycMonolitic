<%@ page import="com.kyc.core.config.AppProperties" %>
<%@ page contentType="text/html; charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>LankaPay | Test Form</title>
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/select2/css/select2.min.css" rel="stylesheet"/>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/crypto-js/crypto-js.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/select2/js/select2.min.js"></script>
    <script>
        // Define baseURL for API calls
        var baseURL = "${pageContext.request.contextPath}";
    </script>
    <script src="${pageContext.request.contextPath}/js/includes/test-page.js"></script>
    <style>
        body {
            background-color: #f8f9fa;
            margin: 0;
            /*height: 100vh;*/
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 10px;
        }

        .container {
            max-width: 900px;
            background: white;
            padding: 15px;
            border-radius: 8px;
            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
            /*max-height: 90vh;*/
            overflow-y: auto;
        }

        .form-section {
            margin-bottom: 10px;
            padding: 10px;
            border: 1px solid #dee2e6;
            border-radius: 4px;
        }

        h3 {
            color: #007bff;
            border-bottom: 1px solid #007bff;
            padding-bottom: 5px;
            font-size: 1.5rem;
            margin-bottom: 10px;
        }

        h5 {
            color: #343a40;
            font-size: 1rem;
            margin: 10px 0;
        }

        .btn-primary, .btn-secondary {
            width: 48%;
            padding: 8px;
            font-size: 0.9rem;
            margin: 1%;
        }

        .form-group {
            margin-bottom: 8px;
        }

        .form-group label {
            font-weight: 600;
            font-size: 0.85rem;
            margin-bottom: 2px;
        }

        .form-control {
            font-size: 0.85rem;
            padding: 5px;
            height: auto;
        }

        .form-check {
            margin-bottom: 8px;
        }

        .row {
            margin-bottom: 8px;
        }

        .button-group {
            display: flex;
            justify-content: space-between;
        }

        .loader-overlay {
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.5);
            justify-content: center;
            align-items: center;
            z-index: 1000;
        }

        .loader {
            border: 8px solid #f3f3f3;
            border-top: 8px solid #007bff;
            border-radius: 50%;
            width: 60px;
            height: 60px;
            animation: spin 1s linear infinite;
        }

        @keyframes spin {
            0% {
                transform: rotate(0deg);
            }
            100% {
                transform: rotate(360deg);
            }
        }
    </style>
</head>
<body>
<!-- Loader overlay -->
<div class="loader-overlay" id="loader">
    <div class="loader"></div>
</div>
<div class="container">
    <h3>KYC Test Form</h3>
    <form id="kycForm">
        <!-- DP ID -->
        <div class="form-section">
            <h5>Workflow Details</h5>
            <div class="row">
                <div class="col-md-8">
                    <div class="form-check">
                        <input type="radio" class="form-check-input" id="lankaPayInd" name="workflow" value="h38ah1o1">
                        <label for="lankaPayInd" class="form-check-label">Individual (h38ah1o1)</label>
                    </div>
                </div>
                <div class="col-md-8">
                    <div class="form-check">
                        <input type="radio" class="form-check-input" id="lankaPayOrg" name="workflow" value="d90re4s1">
                        <label for="lankaPayOrg" class="form-check-label">Org AuthSig (d90re4s1)</label>
                    </div>
                </div>
                <div class="col-md-8">
                    <div class="form-check">
                        <input type="radio" class="form-check-input" id="lankaPayExtOrgAuthSig" name="workflow"
                               value="688fcb77">
                        <label for="lankaPayExtOrgAuthSig" class="form-check-label">Existing Org AuthSig
                            (688fcb77)</label>
                    </div>
                </div>
                <div class="col-md-8">
                    <div class="form-check">
                        <input type="radio" class="form-check-input" id="lankaPayExtOrgApplicant" name="workflow"
                               value="2fdfga1c">
                        <label for="lankaPayExtOrgApplicant" class="form-check-label">Existing Org Applicant
                            (2fdfga1c)</label>
                    </div>
                </div>
                <div class="col-md-8">
                    <div class="form-check">
                        <input type="radio" class="form-check-input" id="lankaPayTrackApplication" name="workflow"
                               value="a92ce30c">
                        <label for="lankaPayTrackApplication" class="form-check-label">Track Status (a92ce30c)</label>
                    </div>
                </div>
                <div class="col-md-8">
                    <div class="form-check">
                        <input type="radio" class="form-check-input" id="lankaPayPinGeneration" name="workflow"
                               value="51aa13d8">
                        <label for="lankaPayPinGeneration" class="form-check-label">Pin Generation (51aa13d8)</label>
                    </div>
                </div>
                <div class="col-md-8">
                    <div class="form-check">
                        <input type="radio" class="form-check-input" id="lankaPayIndRenewal" name="workflow"
                               value="d5c158f4">
                        <label for="lankaPayIndRenewal" class="form-check-label">Individual Renewal (d5c158f4)</label>
                    </div>
                </div>
                <div class="col-md-8">
                    <div class="form-check">
                        <input type="radio" class="form-check-input" id="lankaPayOrgAuthRenewal" name="workflow"
                               value="0e58b2fb">
                        <label for="lankaPayOrgAuthRenewal" class="form-check-label">Org Auth Renewal (0e58b2fb)</label>
                    </div>
                </div>
                <div class="col-md-8">
                    <div class="form-check">
                        <input type="radio" class="form-check-input" id="lankaPayOrgApplicantRenewal" name="workflow"
                               value="a3f23415">
                        <label for="lankaPayOrgApplicantRenewal" class="form-check-label">Org Applicant Renewal (a3f23415)</label>
                    </div>
                </div>
            </div>
        </div>

        <%--        <div class="form-section">--%>
        <%--            <h5>NIC Details (Optional)</h5>--%>
        <%--            <div class="row">--%>
        <%--                <div class="col-md-4">--%>
        <%--                    <div class="form-group">--%>
        <%--                        <label for="NIC">NIC</label>--%>
        <%--                        <input type="text" class="form-control" id="NIC" name="pan" >--%>
        <%--                    </div>--%>
        <%--                </div>--%>
        <%--            </div>--%>
        <%--        </div>--%>
        <div class="form-section">
            <h5>Personal Details (Optional)</h5>
            <div class="row">
                <div class="col-md-4">
                    <div class="form-group">
                        <label for="username">UserName</label>
                        <input type="text" class="form-control" id="username" name="username">
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="form-group">
                        <label for="org_name">Organization Name</label>
                        <input type="text" class="form-control" id="org_name" name="org_name">
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="form-group">
                        <label for="mobile">Mobile Number</label>
<%--                        <input type="tel" class="form-control" id="mobile" name="mobile">--%>
<%--                        <input type="tel" class="form-control" id="mobile" name="mobile"--%>
<%--                                inputmode="numeric" pattern="^[1-9][0-9]{9,}$" maxlength="15" placeholder="Enter mobile number"/>--%>
                        <input type="tel" id="mobile" name="mobile" class="form-control"
                               maxlength="10" pattern="\d{10}" inputmode="numeric" autocomplete="off"
                               placeholder="Enter mobile number" data-intl-tel-input-id="1">
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="form-group">
                        <label for="email">Email ID</label>
                        <input type="email" class="form-control" id="email" name="email">
                    </div>
                </div>
            </div>
        </div>

        <div class="form-section">
            <h5>Verification Settings</h5>
            <div class="row">
                <div class="col-md-6">
                    <div class="form-check">
                        <input class="form-check-input" type="checkbox" id="isMobileVerificationRequired" name="isMobileVerificationRequired" checked>
                        <label class="form-check-label" for="isMobileVerificationRequired">
                            Require Mobile Verification
                        </label>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="form-check">
                        <input class="form-check-input" type="checkbox" id="isEmailVerificationRequired" name="isEmailVerificationRequired" checked>
                        <label class="form-check-label" for="isEmailVerificationRequired">
                            Require Email Verification
                        </label>
                    </div>
                </div>
            </div>
        </div>

        <div class="form-section">
            <h5>Branding and URLs</h5>
            <div class="row">
                <div class="col-md-4">
                    <div class="form-group">
                        <label for="leftLogo">Left Logo Template ID</label>
                        <input type="text" class="form-control" id="leftLogo" name="leftLogo"
                               value="905618f434a84cb69f766a7ef0a65a53">
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="form-group">
                        <label for="rightLogo">Right Logo Template ID</label>
                        <input type="text" class="form-control" id="rightLogo" name="rightLogo"
                               value="e4a1efd2760249b79b08d014cbcb8d9c">
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="form-group">
                        <label for="redirectionURL">Redirection URL</label>
                        <input type="url" class="form-control" id="redirectionURL" name="redirectionURL"
                               value="https://qaserver-int.emudhra.net:18004/emSignerDemo/FetchData.jsp">
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="form-group">
                        <label for="callbackURL">Callback URL</label>
                        <input type="url" class="form-control" id="callbackURL" name="callbackURL"
                               value="https://bashful-hamburger-93.webhook.cool">
                    </div>
                </div>
            </div>
        </div>
        <div class="btn-group text-center d-flex">
            <button type="submit" class="btn btn-primary flex-fill mr-2" id="submitButton">Submit</button>
            <button type="reset" class="btn btn-secondary flex-fill" id="cancelButton">Cancel</button>
        </div>
    </form>
</div>

<script>
    let baseURL = "<%=AppProperties.props().getDEMO_URL()%>";
</script>
</body>
</html>