
package com.realsanfra.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {

        String nomeUsuario = "Usuário";

        if (authentication != null) {
            nomeUsuario = authentication.getName();
        }

        model.addAttribute("nomeUsuario", nomeUsuario);

        return "dashboard";
    }
}
