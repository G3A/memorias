package com.arbolconocimiento.nucleo.i18n;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/api/idioma")
public class ControladorIdioma {

    @GetMapping("/cambiar")
    public String cambiarIdioma(
            @RequestParam String idioma,
            HttpServletResponse response) {
        
        Cookie cookie = new Cookie("idioma_app", idioma);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(31536000); 
        response.addCookie(cookie);

        return "redirect:/";
    }
}