<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="author" content="eMudhra Limited">
    <title>LankaPay | Email Verification</title>
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css">
    <link href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css">
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
</head>
<body>
<%

%>
<div class="container-fluid h-full d-flex flex-column justify-content-center">
    <div class="row">
        <div class="col-12 h-100 minBodyHeight d-flex flex-column justify-content-center">
            <div class="container-fluid  container-xxxl">
                <div class="row justify-content-center">
                    <div class="col-12 col-lg-6 mb-4 px-0 px-md-12px">
                        <div class="container bg-body-tertiary shadow-sm py-4 rounded-4">
                            <div class="row justify-content-center">
                                <div class="col-12 d-flex justify-content-center">
                                    <img id="imgSuccess" width="150" class="mb-2 mb-md-0" alt="emailStatusIcon">
                                </div>
                                <div class="col-12 mt-3">
                                    <h5 class="ei-stepsTitle text-center" id="hdEmailStatus"></h5>
                                    <p class="text-center" id="txtEmailMsg">
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<script>
    $(document).ready(function () {
        function getQueryParam(name) {
            const urlParams = new URLSearchParams(window.location.search);
            return urlParams.get(name);
        }
        const xValue = getQueryParam('x');
        $.ajax({
            url: "email-verify?x=" + encodeURIComponent(xValue),
            type: "POST",
            contentType: "application/json",
            dataType: "json",
            success: function (response) {
                if (response.status) {
                    $("#hdEmailStatus").text(response.message);
                    $("#imgSuccess").attr("src", "images/icons/MailVerifyTick.svg");
                    $("#txtEmailMsg").html("Your email to <strong>" + response?.details?.additionalDetails?.email + "</strong> has been successfully verified.");
                } else {
                    $("#hdEmailStatus").text(response.message);
                    $("#imgSuccess").attr("src", "images/icons/MailVerifyCross.svg");
                    $("#txtEmailMsg").html("Your email to <strong>" + response?.details?.additionalDetails?.email + "</strong> could not be verified. " + (response.message || ""));
                }
            },
            error: function (xhr, status, error) {
                let errorMessage = "Email Verification Failed";
                try {
                    const errorResponse = JSON.parse(xhr.responseText);
                    if (errorResponse.message) {
                        errorMessage = errorResponse.message;
                    }
                } catch (e) {
                    console.error("Failed to parse error response");
                }
                $("#hdEmailStatus").text(errorMessage);
                $("#imgSuccess").attr("src", "assets/icons/MailVerifyCross.svg");
                $("#txtEmailMsg").text("An error occurred during verification of your email.");
            }
        });
    });
</script>
</body>
</html>
