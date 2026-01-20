package com.arbolconocimiento.nucleo.interfaz;

import com.arbolconocimiento.nucleo.i18n.Localizador;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ControladorInterfaz {

    private final Localizador localizador;

    public ControladorInterfaz(Localizador localizador) {
        this.localizador = localizador;
    }

    @GetMapping("/")
    public String inicio(Model modelo) {
        modelo.addAttribute("i18n", localizador);
        return "index";
    }
}