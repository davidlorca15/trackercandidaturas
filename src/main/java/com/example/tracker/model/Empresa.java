package com.example.tracker.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "EMPRESA")
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 100)
    private String sector;

    @Column(length = 255)
    private String web;

    @Column(name = "fechaRegistro")
    private LocalDate fechaRegistro;

    @OneToMany(mappedBy = "empresa", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Oferta> ofertas = new ArrayList<>();

    @OneToMany(mappedBy = "empresaActual", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Contacto> contactos = new ArrayList<>();

    public Empresa() {
    }

    public Empresa(String nombre, String sector, String web, LocalDate fechaRegistro) {
        this.nombre = nombre;
        this.sector = sector;
        this.web = web;
        this.fechaRegistro = fechaRegistro;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public String getWeb() { return web; }
    public void setWeb(String web) { this.web = web; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public List<Oferta> getOfertas() { return ofertas; }
    public void setOfertas(List<Oferta> ofertas) { this.ofertas = ofertas; }

    public List<Contacto> getContactos() { return contactos; }
    public void setContactos(List<Contacto> contactos) { this.contactos = contactos; }

    @Transient
    public int getCandidaturasActivas() {
        return ofertas != null ? ofertas.size() : 0;
    }

    @Override
    public String toString() {
        return nombre != null ? nombre : "";
    }
}