package com.example.tracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "CONTACTO")
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 150)
    private String email;

    @Column(length = 40)
    private String telefono;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresaActual;

    @Column(length = 120)
    private String puesto;

    @Column(name = "fechaContacto")
    private LocalDate fechaContacto;

    @Column(columnDefinition = "TEXT")
    private String notas;

    public Contacto() {
    }

    public Contacto(String nombre, String email, String telefono, Empresa empresaActual,
                    String puesto, LocalDate fechaContacto, String notas) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.empresaActual = empresaActual;
        this.puesto = puesto;
        this.fechaContacto = fechaContacto;
        this.notas = notas;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public Empresa getEmpresaActual() { return empresaActual; }
    public void setEmpresaActual(Empresa empresaActual) { this.empresaActual = empresaActual; }

    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) { this.puesto = puesto; }

    public LocalDate getFechaContacto() { return fechaContacto; }
    public void setFechaContacto(LocalDate fechaContacto) { this.fechaContacto = fechaContacto; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}