package com.kyc.core.logs;

import com.kyc.core.config.ApiErrorProperties;

import java.io.IOException;

public interface Logger<T> {
    void debug(String log, Object id) throws Exception;
    void request(String log, Object id) throws Exception;
    void error(String log, Object id, Exception ex);
    void response(String log, Object id) throws Exception;
    void error(String log, Object id, ApiErrorProperties ex);
    void separator() throws IOException;
}
