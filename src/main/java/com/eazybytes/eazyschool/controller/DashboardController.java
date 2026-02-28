package com.eazybytes.eazyschool.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class DashboardController {

    @RequestMapping("/dashboard")
    public String displayDashboard(Model model, Authentication authentication, HttpSession session) {
        if(null != authentication) {
            model.addAttribute("username", authentication.getName());
            model.addAttribute("roles", authentication.getAuthorities().toString());
        }

        Object successMessage = session.getAttribute("successMessage");
        if (successMessage != null) {
            model.addAttribute("successMessage", successMessage.toString());
            session.removeAttribute("successMessage");
        }

        return "dashboard.html";
    }

}
