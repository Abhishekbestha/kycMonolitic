package com.kyc.controller.web;

import com.kyc.service.impl.ProvinceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/web")
public class ProvinceControllers {

    @GetMapping("getCountries")
    public ResponseEntity<?> getCountries() {
        return ProvinceImpl.getCountries();
    }

    @GetMapping("getProvinces")
    public ResponseEntity<?> getProvinces() {
        return ProvinceImpl.getProvinces();
    }

    @GetMapping("getPostCodes")
    public ResponseEntity<?> getPostCodes(@RequestParam("province") String province) {
        return ProvinceImpl.getPostCodes(province);
    }

    @GetMapping("getPostOffices")
    public ResponseEntity<?> getPostOffices(@RequestParam("postCode") String postCode) {
        return ProvinceImpl.getPostOffices(postCode);
    }
}
