package com.arbolconocimiento;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class ArbolConocimientoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArbolConocimientoApplication.class, args);
    }

}