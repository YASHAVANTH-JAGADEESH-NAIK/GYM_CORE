package com.gymmanager.app.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {
    @Value("${app.name:GYM CORE}")
    private String appName;

    @ModelAttribute("appName")
    public String appName() {
        return appName;
    }
}
