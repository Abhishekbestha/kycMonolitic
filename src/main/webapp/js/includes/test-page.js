$(document).ready(function () {
    // Show loader
    function showLoader() {
        document.getElementById("loader").style.display = "flex";
        document.getElementById("submitButton").disabled = true;
    }

    // Hide loader
    function hideLoader() {
        document.getElementById("loader").style.display = "none";
        document.getElementById("submitButton").disabled = false;
    }
    // Initialize Select2 for country dropdown
    $('#country').select2({
        placeholder: "Select a country",
        allowClear: true,
        width: '100%'
    });

    $('#kycForm').on('submit', async function (event) {
        event.preventDefault();
        showLoader();
        const form = this;
        if (form.checkValidity() === false) {
            event.stopPropagation();
            $(form).addClass('was-validated');
            return;
        }

        // Generate UUID for transaction ID
        const generateUUID = () => {
            return 'xxxxxxxxxxxx4xxxyxxxxxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
                const r = Math.random() * 16 | 0;
                const v = c === 'x' ? r : (r & 0x3 | 0x8);
                return v.toString(16);
            });
        };

        // Generate transaction ID and timestamp
        let txnId = generateUUID().replace(/-/g, '');
        let timestamp = new Date().toLocaleString("sv-SE", { timeZone: "Asia/Kolkata" }).replace(" ", "T");
        let hashValue = CryptoJS.SHA256(txnId + timestamp + "569772275181").toString();

        // First API: Generate Token
        const generateTokenUrl = baseURL + "/api/generateToken";
        const tokenRequestBody = {
            "meta": {
                "ver": "1.0",
                "ts": timestamp,
                "txn": txnId,
                "hash": hashValue
            },
            "request": {
                "clientCode": "260449"
            }
        };

        try {
            const tokenResponse = await fetch(generateTokenUrl, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(tokenRequestBody)
            });

            if (!tokenResponse.ok) {
                throw new Error(`Token API failed with status ${tokenResponse.status}`);
            }

            const tokenData = await tokenResponse.json();
            if (tokenData.meta.status !== "1") {
                throw new Error("Token generation failed");
            }

            const token = tokenData.response.token;

            // Collect form data
            const formData = new FormData(form);
            const workflowId = formData.get('workflow') || "aa36e77a";
            const dobValue = formData.get('dob') ? new Date(formData.get('dob')).toLocaleDateString('en-GB').split('/').reverse().join('-') : "";
            const blockids = $('input[name="blockID"]:checked').map(function () { return this.value; }).get().join(',');

            // Get verification requirements
            const isMobileVerificationRequired = $('#isMobileVerificationRequired').is(':checked');
            const isEmailVerificationRequired = $('#isEmailVerificationRequired').is(':checked');

            // Second API: Initiate Transaction
            const initiateTxnUrl = baseURL + "/api/initiateTxn";
            const initiateTxnRequestBody = {
                "meta": {
                    "ver": "1.0",
                    "ts": timestamp,
                    "txn": txnId,
                    "hash": hashValue
                },
                "request": {
                    "authentication": {
                        "clientCode": "260449",
                        "token": token
                    },
                    "workflowDetails": {
                        "workflowid": workflowId
                    },
                    "personalDetails": {
                        "username": {
                            "value": formData.get('username') || ""
                        },
                        "mobileNumber": {
                            "value": formData.get('mobile') || "",
                            "isdCode": "",
                            "isVerificationRequired": isMobileVerificationRequired
                        },
                        "emailID": {
                            "value": formData.get('email') || "",
                            "isVerificationRequired": isEmailVerificationRequired
                        },
                        "orgDetails": {
                            "name": formData.get('org_name') || ""
                        }
                    },
                    "brandingDetails": {
                        "leftLogoTemplateID": formData.get('leftLogo'),
                        "rightLogoTemplateID": formData.get('rightLogo')
                    },
                    "urls": {
                        "redirectionURL": formData.get('redirectionURL'),
                        "callBackURL": formData.get('callbackURL')
                    }
                }
            };

            const initiateTxnResponse = await fetch(initiateTxnUrl, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(initiateTxnRequestBody)
            });

            if (!initiateTxnResponse.ok) {
                hideLoader();
                throw new Error(`Initiate Txn API failed with status ${initiateTxnResponse.status}`);
            }
            const initiateTxnData = await initiateTxnResponse.json();
            hideLoader();
            if (initiateTxnData.status) {
                location.href = baseURL + "/index?txnref=" + initiateTxnData.txnref;
            }
            else {
                hideLoader();
                alert(initiateTxnData.errorCode + " :: " + initiateTxnData.errorMessage);
            }
        } catch (error) {
            hideLoader();
            console.error("Error:", error);
            alert("An error occurred. Please try again.");
        }
    });
});