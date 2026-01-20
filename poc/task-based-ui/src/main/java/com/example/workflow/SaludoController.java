package com.example.workflow;// Controller.java
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/xhtmx-demo")
public class SaludoController {
    
    @GetMapping
    public String index() {
        return "index";
    }
    
    @PostMapping("/saludo")
    public String greet(String name, Model model) {
        model.addAttribute("greeting", "Hello, " + name + "!");
        return "fragments :: saludos";
    }
}