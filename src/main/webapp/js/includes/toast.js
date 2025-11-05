function toastrmessg(Type, msg, url = null) {
    $(".msgBox, .msgBoxBackGround").remove();
    if (Type == "confirm") {
        $.msgBox({
            title: Type,
            content: msg,
            type: Type,
            buttons: [{value: "Yes"}, {value: "No"}],
            success: function (result) {
                if (result == "Yes") {
                    window.location.href = url;
                }
            }
        });
    }
    if (Type == "success") {
        $.msgBox({
            title: Type,
            content: msg,
            showButtons: true,
            type: Type,
            success: function (result) {
                if (url != null) {
                    window.location.href = url;
                }

            }
        });
    }
    if (Type == "error") {
        $.msgBox({
            title: Type,
            content: msg,
            type: Type,
            showButtons: true,
            opacity: 0.5,
            success: function (result) {
                if (url != null) {
                    window.location.href = url;
                }
            }
        });
    }
    if (Type == "info") {
        $.msgBox({
            title: Type,
            content: msg,
            type: Type,
            showButtons: true,
            success: function (result) {
                if (url != null) {
                    window.location.href = url;
                }
            }
        });
    }
}

let msgBoxImagePath = "../Images/";

jQuery.msgBox = msg;

function msg(options) {
    console.log(options);
    let divMsgBoxContentClass;
    let url = $(location).attr("href");
    let myFilename = getPageName(url);
    if (myFilename == "" || myFilename == "index" || myFilename == "login") {
        msgBoxImagePath = "../Images/"
    }
    let isShown = false;
    let typeOfValue = typeof options;
    let defaults = {
        content: (typeOfValue == "string" ? options : "Message"),
        title: "Warning",
        type: "alert",
        autoClose: false,
        timeOut: 0,
        modal: false,
        showButtons: true,
        buttons: [{value: "OK"}],
        inputs: [{type: "text", name: "userName", header: "Username"}, {
            type: "password",
            name: "password",
            header: "Password"
        }],
        success: function (result) {
        },
        beforeShow: function () {
        },
        afterShow: function () {
        },
        beforeClose: function () {
        },
        afterClose: function () {
        },
        opacity: 0.1
    };
    options = typeOfValue == "string" ? defaults : options;
    if (options.type != null) {
        switch (options.type) {
            case "alert":
                options.title = options.title == null ? "Warning" : options.title;
                break;
            case "success":
                options.title = options.title == null ? "Information" : options.title;
                break;
            case "error":
                options.title = options.title == null ? "Error" : options.title;
                break;
            case "confirm":
                options.title = options.title == null ? "Confirmation" : options.title;
                options.buttons = options.buttons == null ? [{value: "Yes"}, {value: "No"}, {value: "Cancel"}] : options.buttons;
                break;
            case "prompt":
                options.title = options.title == null ? "Log In" : options.title;
                options.buttons = options.buttons == null ? [{value: "Login"}, {value: "Cancel"}] : options.buttons;
                break;
            default:
                image = "alert.png";
        }
    }
    options.timeOut = options.timeOut == null ? (options.content == null ? 500 : options.content.length * 70) : options.timeOut;
    options = $.extend({}, defaults, options);
    if (options.autoClose) {
        setTimeout(hide, options.timeOut);
    }

    let image = "";
    let color = "";
    let msgBoxBgClass = "";
    let buttonClass = "";
    let borderClass=""
    let toastTextColor="";

    switch (options.type) {
        case "alert":
            image = "fa-solid fa-triangle-exclamation";
            color = "#f0ad4e";
            msgBoxBgClass = "bg-warning bg-opacity-25";
            buttonClass = "btn btn-warning";
            borderClass = "border-warning";
            toastTextColor = "text-warning";
            break;
        case "info":
            image = "fa-solid fa-circle-info";
            color = "#5bc0de";
            msgBoxBgClass = "bg-info bg-opacity-25";
            buttonClass = "btn btn-info";
            borderClass = "border-info";
            toastTextColor = "text-info";
            break;
        case "error":
            image = "fa-solid fa-circle-xmark";
            color = "#d9534f";
            msgBoxBgClass = "bg-danger bg-opacity-25";
            buttonClass = "btn btn-danger";
            borderClass = "border-danger";
            toastTextColor = "text-danger";
            break;
        case "confirm":
            image = "fa-solid fa-circle-exclamation";
            color = "#f0ad4e";
            msgBoxBgClass = "bg-warning bg-opacity-25";
            buttonClass = "btn btn-warning";
            borderClass = "border-warning"
            toastTextColor = "text-warning";
            break;
        case "success":
            image = "fa-solid fa-circle-check";
            color = "#5cb85c";
            msgBoxBgClass = "bg-success bg-opacity-25";
            buttonClass = "btn btn-success";
            borderClass = "border-success";
            toastTextColor = "text-success";
            break;
        case "prompt":
            image = "fa-solid fa-user";
            color = "#5bc0de";
            msgBoxBgClass = "bg-primary bg-opacity-25";
            buttonClass = "btn btn-primary";
            borderClass = "border-primary";
            toastTextColor = "text-primary";
            break;
        default:
            image = "alert.png";
            msgBoxBgClass = "bg-secondary bg-opacity-25";
            buttonClass = "btn btn-secondary";
            borderClass = "border-secondary"
            toastTextColor = "text-secondary";
    }

    let divId = "msgBox" + new Date().getTime();

    /* i was testing with ($.browser.msie  && parseInt($.browser.version, 10) === 7) but $.browser.msie is not working with jQuery 1.9.0 :S. Alternative method: */
    if (navigator.userAgent.match(/msie 7/i) !== null) {
        divMsgBoxContentClass = "msgBoxContentIEOld";
    } else {
        divMsgBoxContentClass = "msgBoxContent";
    }

    let divMsgBoxId = divId;
    let divMsgBoxContentId = divId + "Content";
    let divMsgBoxImageId = divId + "Image";
    let divMsgBoxButtonsId = divId + "Buttons";
    let divMsgBoxBackGroundId = divId + "BackGround";
    let firstButtonId = divId + "FirstButton";
    let buttons = "";
    let isFirstButton = true;
    $(options.buttons).each(function (index, button) {
        let add = "";
        if (isFirstButton) {
            add = ' id="' + firstButtonId + '"';
            isFirstButton = false;
        }
        buttons += "<input class=\"" + buttonClass + " px-4 py-2 fs-8 msgButton\" type=\"button\" name=\"" + button.value + "\" value=\"" + button.value + "\"" + add + "/>";
    });

    let inputs = "";
    $(options.inputs).each(function (index, input) {
        let type = input.type;
        if (type == "checkbox" || type == "radiobutton") {
            inputs += "<div class=\"msgInput\">" +
                "<input type=\"" + input.type + "\" name=\"" + input.name + "\" " + (input.checked == null ? "" : "checked ='" + input.checked + "'") + " value=\"" + (typeof input.value == "undefined" ? "" : input.value) + "\" />" +
                "<text>" + input.header + "</text>" +
                "</div>";
        } else {
            inputs += "<div class=\"msgInput\">" +
                "<span class=\"msgInputHeader\">" + input.header + "</span>" +
                "<input type=\"" + input.type + "\" name=\"" + input.name + "\" value=\"" + (typeof input.value == "undefined" ? "" : input.value) + "\" " +
                (typeof input.size !== undefined ? " size='" + input.size + "' " : "") +
                (typeof input.maxlength !== undefined ? " maxlength='" + input.maxlength + "' " : "") +
                " class=\"form-control\" />" +
                "</div>";
        }
    });

    let divBackGround = "<div id=\"" + divMsgBoxBackGroundId + "\" class=\"msgBoxBackGround\"></div>";
    let divTitle = "";// "<div class=\"msgBoxTitle\">" + options.title + "</div>";
    let divContainer = "<div class=\"msgBoxContainer d-flex align-items-center gap-2 my-2 fs-8\"><div id=\"" + divMsgBoxImageId + "\" class=\"msgBoxImage\"><i class=\"mb-0 fs-6 " + toastTextColor + " " + image + "\"></i></div><div id=\"" + divMsgBoxContentId + "\" class=\"" + divMsgBoxContentClass + "\"><p class=\"mb-0 " + toastTextColor + "\"><span>" + options.content + "</span></p></div></div>";
    let divButtons = "<div id=\"" + divMsgBoxButtonsId + "\" class=\"msgBoxButtons d-flex justify-content-end gap-2\">" + buttons + "</div>";    let divInputs = "<div class=\"msgBoxInputs\">" + inputs + "</div>";

    let divMsgBox;
    let divMsgBoxContent;
    let divMsgBoxImage;
    let divMsgBoxButtons;
    let divMsgBoxBackGround;

    if (options.type == "prompt") {
        let msgHeading = "<div class=\"fs-6 font-medium mb-12px border-bottom pb-2 " + toastTextColor + " " + borderClass + "\">Message</div>";
        let msgContentWrap = "<div class=\"msgContentWrap " + msgBoxBgClass + "\">" + msgHeading + divTitle + "<div>" + divContainer + (options.showButtons ? divButtons + "</div>" : "</div>") + "</div>";

        $("body").append(divBackGround + "<div id=\"" + divMsgBoxId + "\" class=\"msgBox\">" + msgContentWrap + "</div>");
        divMsgBox = $("#" + divMsgBoxId);
        divMsgBoxContent = $("#" + divMsgBoxContentId);
        divMsgBoxImage = $("#" + divMsgBoxImageId);
        divMsgBoxButtons = $("#" + divMsgBoxButtonsId);
        divMsgBoxBackGround = $("#" + divMsgBoxBackGroundId);

        divMsgBoxImage.remove();
        divMsgBoxContent.html(divInputs);
    } else {
        let msgHeading = "<div class=\"fs-6 font-medium mb-12px border-bottom pb-2 " + toastTextColor + " " + borderClass + "\">Message</div>";
        let msgContentWrap = "<div class=\"msgContentWrap " + msgBoxBgClass + "\">" + msgHeading + divTitle + "<div>" + divContainer + (options.showButtons ? divButtons + "</div>" : "</div>") + "</div>";

        $("body").append(divBackGround + "<div id=\"" + divMsgBoxId + "\" class=\"msgBox\">" + msgContentWrap + "</div>");
        divMsgBox = $("#" + divMsgBoxId);
        divMsgBoxContent = $("#" + divMsgBoxContentId);
        divMsgBoxImage = $("#" + divMsgBoxImageId);
        divMsgBoxButtons = $("#" + divMsgBoxButtonsId);
        divMsgBoxBackGround = $("#" + divMsgBoxBackGroundId);
    }

    show();

    function show() {
        if (isShown) {
            return;
        }
        options.beforeShow();
        $(divMsgBoxId + "," + divMsgBoxBackGroundId).fadeIn(0);
        setTimeout(options.afterShow, 200);
        $("#" + firstButtonId).focus();
        isShown = true;
    }

    function hide() {
        if (!isShown) {
            return;
        }
        options.beforeClose();
        divMsgBox.addClass("hide");
        setTimeout(function () {
            divMsgBox.remove();
            divMsgBoxBackGround.remove();
        }, 400);
        setTimeout(options.afterClose, 300);
        $(window).unbind("resize");
        isShown = false;
    }

    function getDocHeight() {
        let D = document;
        return Math.max(
            Math.max(D.body.scrollHeight, D.documentElement.scrollHeight),
            Math.max(D.body.offsetHeight, D.documentElement.offsetHeight),
            Math.max(D.body.clientHeight, D.documentElement.clientHeight));
    }

    function getFocus() {
        divMsgBox.fadeOut(200).fadeIn(200);
    }

    $("input.msgButton").click(function (e) {
        e.preventDefault();
        let value = $(this).val();
        if (options.type != "prompt") {
            options.success(value);
        } else {
            let inputValues = [];
            $("div.msgInput input").each(function (index, domEle) {
                let name = $(this).attr("name");
                let value = $(this).val();
                let type = $(this).attr("type");
                if (type == "checkbox" || type == "radiobutton") {
                    inputValues.push({name: name, value: value, checked: $(this).attr("checked")});
                } else {
                    inputValues.push({name: name, value: value});
                }
            });
            options.success(value, inputValues);
        }
        hide();
    });
}
