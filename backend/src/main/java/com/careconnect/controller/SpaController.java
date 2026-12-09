package com.careconnect.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
/** React route reloads resolve to the compiled SPA when served from the combined container. */
@Controller
public class SpaController {
    @GetMapping({"/login","/patients","/patients/{id}","/enquiries","/enquiries/{id}","/appointments","/follow-ups","/audit-logs","/users"})
    public String frontend() { return "forward:/index.html"; }
}
