package com.kyc.controller.internal;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public ModelAndView getErrorPages(HttpServletRequest httpRequest) {
        String reqURI = httpRequest.getAttribute("jakarta.servlet.forward.request_uri").toString();
        String contextPath = httpRequest.getContextPath();
        String getQueryString = httpRequest.getQueryString();

        if (reqURI != null && reqURI.startsWith("/KycSystems/api/")) {
            return null;
        }

        if (null == getQueryString || getQueryString.equals(null) || getQueryString.equals("null") || getQueryString.isEmpty()) {
            getQueryString = "";
        }

        RedirectView rv = new RedirectView();
        String path = "";

        if (reqURI.endsWith(".jsp") || reqURI.endsWith(".php")) {
            String[] val = null;

            if (reqURI.endsWith(".jsp")) {
                val = reqURI.split("\\.jsp");
            } else {
                val = reqURI.split("\\.php");
            }

            path = val[0];
            rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
            if (null == getQueryString || getQueryString.equals(null) || getQueryString.equals("null") || getQueryString.isEmpty()) {
                rv.setUrl(path);
            } else {
                rv.setUrl(path + "?" + getQueryString);
            }
            ModelAndView mv = new ModelAndView(rv);
            return mv;
        } else if (reqURI.contains(".jsp") || reqURI.endsWith(".php")) {
            String[] val = reqURI.split("\\?");
            String firstValue = val[0];
            String secondValue = val[1];
            String[] queryParam = null;

            if (firstValue.endsWith(".jsp")) {
                queryParam = firstValue.split("\\.jsp");
            } else {
                queryParam = firstValue.split("\\.php");
            }

            String param1 = queryParam[0];
            rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
            rv.setUrl(param1 + "?" + secondValue);
            ModelAndView mv = new ModelAndView(rv);
            return mv;
        } else {
            Object status = httpRequest.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
            if (status != null) {
                Integer statusCode = Integer.valueOf(status.toString());
                path = "/error-" + statusCode;
            }
            rv.setUrl(contextPath + path);
            ModelAndView mv = new ModelAndView(rv);
            return mv;
        }
    }
}