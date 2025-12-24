package com.kyc.controller.internal;

import com.kyc.core.config.AppProperties;
import com.kyc.service.sql.MasProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;

@RestController
public class ConfigReloadController {

    @RequestMapping("/ConfigReload")
    public ResponseEntity<?> ConfigReload(@RequestParam("key") String key) {
        String token = "";
        try {
            MasProperties beforeReload = AppProperties.masProps();
            System.out.println("BEFORE RELOAD - Bean Instance: " + System.identityHashCode(beforeReload));
            System.out.println("BEFORE RELOAD - Sample Value (API_KEY): " + beforeReload.getAPI_KEY());

            String confToken = new String(Base64.getDecoder().decode(beforeReload.getConfigToken().getBytes()));
            token = new String(Base64.getDecoder().decode(key.getBytes()));
            if (confToken.equalsIgnoreCase(token)) {
                MasProperties reloadedBean = MasProperties.reloadConfig();
                System.out.println("RELOADED - Bean Instance: " + System.identityHashCode(reloadedBean));
                System.out.println("RELOADED - Sample Value (API_KEY): " + reloadedBean.getAPI_KEY());

                MasProperties afterReload = AppProperties.masProps();
                System.out.println("AFTER RELOAD - Bean Instance: " + System.identityHashCode(afterReload));
                System.out.println("AFTER RELOAD - Sample Value (API_KEY): " + afterReload.getAPI_KEY());
                System.out.println("ARE SAME INSTANCE? " + (reloadedBean == afterReload));

                return new ResponseEntity<>("Configuration Loaded Successfully", HttpStatus.OK);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Configuration not Loaded: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>("", HttpStatus.BAD_REQUEST);
    }

}

