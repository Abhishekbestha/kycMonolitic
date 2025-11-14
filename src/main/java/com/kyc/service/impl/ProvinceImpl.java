package com.kyc.service.impl;

import com.kyc.model.Country;
import com.kyc.service.sql.ProvinceSql;
import com.kyc.core.utils.CommonUtils;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;

public class ProvinceImpl {

    public static ResponseEntity<?> getCountries() {
        try {
            List<Country> countries = ProvinceSql.fetchCountries();
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(countries);
        } catch (Exception e) {
            CommonUtils.errorStackTrace("ProvinceImpl", e);
            return ResponseEntity.status(500).body(new HashMap<String, Object>() {{
                put("status", false);
                put("message", "Error fetching countries");
            }});
        }
    }

    public static ResponseEntity<?> getProvinces() {
        try {
            List<String> provinces = ProvinceSql.fetchProvince();
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(provinces);
        } catch (Exception e) {
            CommonUtils.errorStackTrace("SubscriberController", e);
            return ResponseEntity.status(500).body(new HashMap<String, Object>() {{
                put("status", false);
                put("message", "Error fetching provinces");
            }});
        }
    }

    public static ResponseEntity<?> getPostCodes(String province) {
        try {
            List<String> postCodes = ProvinceSql.fetchPostCode(province);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(postCodes);
        } catch (Exception e) {
            CommonUtils.errorStackTrace("SubscriberController", e);
            return ResponseEntity.status(500).body(new HashMap<String, Object>() {{
                put("status", false);
                put("message", "Error fetching post codes");
            }});
        }
    }

    public static ResponseEntity<?> getPostOffices(String postCode) {
        try {
            List<String> postOffices = ProvinceSql.fetchPostOffice(postCode);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(postOffices);
        } catch (Exception e) {
            CommonUtils.errorStackTrace("SubscriberController", e);
            return ResponseEntity.status(500).body(new HashMap<String, Object>() {{
                put("status", false);
                put("message", "Error fetching post offices");
            }});
        }
    }

}
