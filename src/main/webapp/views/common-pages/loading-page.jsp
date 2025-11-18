<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 8/13/2025
  Time: 4:51 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>KYC - LankaPay</title>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
</head>
<body>
<script>
    $(function() {
        $('body').css({
            'display': 'flex',
            'justify-content': 'center',
            'align-items': 'center',
            'height': '100vh',
            'margin': '0',
            'font-family': 'Arial, sans-serif',
            'background-color': '#f0f0f0'
        });

        // Hide all existing body content
        $('body > *').hide();

        // Append redirect message with styled box
        $('body').append(
            $('<div>', {
                id: 'redirectMessage',
                text: 'Redirecting ...!'
            }).css({
                'font-size': '14px',
                'color': '#333',
                'background-color': '#ffffff',
                'padding': '20px 40px',
                'border-radius': '8px',
                'box-shadow': '0 4px 8px rgba(0, 0, 0, 0.1)',
                'text-align': 'center'
            })
        );
    });

    const params = new URLSearchParams(window.location.search);
    const x = params.get("x");
    const state = params.get("state");
    const txn = params.get("txn");
    window.location.href = "digilocker-callback?x=" + encodeURIComponent(x) + "&state=" + encodeURIComponent(state) + "&txn=" + encodeURIComponent(txn);

</script>
</body>
</html>
