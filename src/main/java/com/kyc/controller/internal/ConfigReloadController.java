package com.kyc.controller.internal;

import com.kyc.core.config.AppProperties;
import com.kyc.service.sql.MasProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;

@RestController
public class ConfigReloadController {

    @Autowired
    private MasProperties masProperties;

    @RequestMapping("/ConfigReload")
    public ResponseEntity<?> ConfigReload(@RequestParam("key") String key) {
        String token = "";
        try {
            String confToken = new String(Base64.getDecoder().decode(AppProperties.masProps().getConfigToken().getBytes()));
            token = new String(Base64.getDecoder().decode(key.getBytes()));
            if (confToken.equalsIgnoreCase(token)) {
                masProperties.reloadConfig();
                return new ResponseEntity<>("Configuration Loaded Successfully", HttpStatus.OK);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Configuration not Loaded", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>("", HttpStatus.BAD_REQUEST);
    }

}
