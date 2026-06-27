package com.crm.certificate.config;

import java.security.Principal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalLayoutAdvice {

    @Value("${spring.application.name:crm-certificate-management}")
    private String applicationName;

    @Value("${app.version:0.0.1-SNAPSHOT}")
    private String applicationVersion;

    @ModelAttribute("currentUser")
    public String currentUser(Principal principal) {
        return principal == null ? "Guest" : principal.getName();
    }

    @ModelAttribute("applicationName")
    public String applicationName() {
        return applicationName;
    }

    @ModelAttribute("applicationVersion")
    public String applicationVersion() {
        return applicationVersion;
    }
}

