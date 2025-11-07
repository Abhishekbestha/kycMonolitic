package com.kyc.core.config;

import com.kyc.service.sql.MasProperties;

public class AppProperties {

    public static PropertyInputs props() {
        return ApplicationContextProvider.getBean(PropertyInputs.class);
    }

    public static MasProperties masProps() {
        return ApplicationContextProvider.getBean(MasProperties.class);
    }

}
