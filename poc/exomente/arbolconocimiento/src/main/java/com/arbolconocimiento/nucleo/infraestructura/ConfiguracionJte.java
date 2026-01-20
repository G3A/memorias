package com.arbolconocimiento.nucleo.infraestructura;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class ConfiguracionJte implements WebMvcConfigurer {

    @Value("${gg.jte.development-mode:false}")
    private boolean modoDesarrollo;

    @Value("${gg.jte.template-location:src/main/jte}")
    private String ubicacionPlantillas;

    @Bean
    public TemplateEngine templateEngine() {
        if (modoDesarrollo) {
            // Modo Desarrollo: Carga archivos directamente para recarga en caliente
            Path sourceRoot = Paths.get(ubicacionPlantillas);
            DirectoryCodeResolver codeResolver = new DirectoryCodeResolver(sourceRoot);
            return TemplateEngine.create(codeResolver, ContentType.Html);
        } else {
            // Modo Producción: Usa las clases pre-compiladas por Maven
            return TemplateEngine.createPrecompiled(ContentType.Html);
        }
    }
}