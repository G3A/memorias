package com.arbolconocimiento.funcionalidades.nodos;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RepositorioNodos extends JpaRepository<Nodo, UUID> {

    // Nodos raíz (sin padre) ordenados por fecha de creación descendente
    List<Nodo> findByPadreIdIsNullOrderByCreadoDesc();

    // Hijos directos de un nodo
    List<Nodo> findByPadreIdOrderByCreadoDesc(UUID padreId);

}