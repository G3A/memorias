package com.arbolconocimiento.funcionalidades.nodos;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "nodos", indexes = {
    @Index(name = "idx_padre_id", columnList = "padre_id"),
    @Index(name = "idx_creado", columnList = "creado")
})
public class Nodo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @Column(name = "tipo_id")
    private UUID tipoId;

    @Column(name = "padre_id")
    private UUID padreId;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant creado;

    @UpdateTimestamp
    private Instant modificado;

    public Nodo() {}

    public Nodo(String contenido, UUID tipoId, UUID padreId) {
        this.contenido = contenido;
        this.tipoId = tipoId;
        this.padreId = padreId;
    }

    public UUID getId() { return id; }
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }
    public UUID getTipoId() { return tipoId; }
    public void setTipoId(UUID tipoId) { this.tipoId = tipoId; }
    public UUID getPadreId() { return padreId; }
    public void setPadreId(UUID padreId) { this.padreId = padreId; }
    public Instant getCreado() { return creado; }
    public Instant getModificado() { return modificado; }
    
    // Helper para visualización corta (ej: #a1b2c3d4)
    public String getIdCorto() {
        return id != null ? id.toString().substring(0, 8) : "";
    }
}