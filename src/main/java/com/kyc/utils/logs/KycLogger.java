package com.kyc.utils.logs;

import com.kyc.utils.config.ApiErrorProperties;

public interface KycLogger<T> {
    void debug(String log, Object id) throws Exception;
    void request(String log, Object id) throws Exception;
    void error(String log, Object id, Exception ex);
    void response(String log, Object id) throws Exception;
    void error(String log, Object id, ApiErrorProperties ex);
}
