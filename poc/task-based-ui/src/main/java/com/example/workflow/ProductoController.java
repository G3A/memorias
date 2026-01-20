package com.example.workflow;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @GetMapping
    public String listarProductos(Model model) {
        List<Producto> productos = new ArrayList<>();
        Producto servilletas= new Producto();
        servilletas.setNombre("Servilletas");
        servilletas.setDescripcion("Papel de aseo personal * 100 hojas");
        productos.add(servilletas);
        Producto cubiertos= new Producto();
        cubiertos.setNombre("Cubiertos");
        cubiertos.setDescripcion("Set de 1 tenedor y 1 cuchillo plástico");
        productos.add(cubiertos);// obtener productos
        model.addAttribute("productos", productos);
        return "productos/lista";
    }
}