package com.kyc.model.estamp;

import java.util.List;

public class AuthorizeAppResponse {

    private String IsSuccess;
    private List<String> Messages;
    private int ErrorCode;
    private AuthSubResponse Response;

    public String getIsSuccess() {
        return IsSuccess;
    }

    public void setIsSuccess(String IsSuccess) {
        this.IsSuccess = IsSuccess;
    }

    public List<String> getMessages() {
        return Messages;
    }

    public void setMessages(List<String> Messages) {
        this.Messages = Messages;
    }

    public int getErrorCode() {
        return ErrorCode;
    }

    public void setErrorCode(int ErrorCode) {
        this.ErrorCode = ErrorCode;
    }

    public AuthSubResponse getResponse() {
        return Response;
    }

    public void setResponse(AuthSubResponse Response) {
        this.Response = Response;
    }

}
