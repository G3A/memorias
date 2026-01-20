package com.arbolconocimiento.funcionalidades.nodos;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioNodos {

    private final RepositorioNodos repositorio;

    public ServicioNodos(RepositorioNodos repositorio) {
        this.repositorio = repositorio;
    }

    // Caché inteligente: usa "raiz" como clave si el padreId es null
    @Cacheable(value = "arbolNodos", key = "#padreId == null ? 'raiz' : #padreId")
    public List<Nodo> obtenerHijos(UUID padreId) {
        if (padreId == null) {
            return repositorio.findByPadreIdIsNullOrderByCreadoDesc();
        }
        return repositorio.findByPadreIdOrderByCreadoDesc(padreId);
    }

    @Transactional
    // Al crear, invalidamos la caché del padre (o raíz) y la caché de búsquedas
    @CacheEvict(value = {"arbolNodos", "busquedas"}, allEntries = true)
    public Nodo crearNodo(String contenido, UUID padreId) {
        // Tipo temporal (se reemplazará en el futuro slice de Tipos)
        UUID tipoDefault = UUID.randomUUID(); 
        
        Nodo nodo = new Nodo(contenido, tipoDefault, padreId);
        return repositorio.save(nodo);
    }

    @Transactional
    @CacheEvict(value = {"arbolNodos", "busquedas"}, allEntries = true)
    public void eliminarNodo(UUID id) {
        repositorio.deleteById(id);
    }
    
    public Nodo obtenerPorId(UUID id) {
        return repositorio.findById(id)
            .orElseThrow(() -> new RuntimeException("Nodo no encontrado: " + id));
    }
}