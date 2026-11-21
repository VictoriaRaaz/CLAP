package com.example.clap.entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Integer idCategoria;

    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Column(name = "nombre_categoria", nullable = false)
    private String nombreCategoria;

    @Column(name = "descripcion_categoria")
    private String descripcionCategoria;

    @Column(name = "imagen_portada_categoria")
    private String imagenPortadaCategoria;

    @Column(name = "icono")
    private String icono;

    // muchas categorías pueden tener una misma categoría padre
    @ManyToOne
    @JoinColumn(name = "id_categoria_padre")
    @JsonIgnore 
    private Categoria categoriaPadre;

    // una categoría puede tener muchas subcategorías
    @OneToMany(mappedBy = "categoriaPadre")
    private List<Categoria> subcategorias = new ArrayList<>();

    // Relación N:M con Negocio
    @ManyToMany(mappedBy = "categorias")
    @JsonIgnore
    private Set<Negocio> negocios = new HashSet<>();

    // GETTERS Y SETTERS
    public Integer getIdCategoria() {
        return idCategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public String getDescripcionCategoria() {
        return descripcionCategoria;
    }

    public void setDescripcionCategoria(String descripcionCategoria) {
        this.descripcionCategoria = descripcionCategoria;
    }

    public String getImagenPortadaCategoria() {
        return imagenPortadaCategoria;
    }

    public void setImagenPortadaCategoria(String imagenPortadaCategoria) {
        this.imagenPortadaCategoria = imagenPortadaCategoria;
    }

    public String getIcono() {
        return icono;
    }

    public void setIcono(String icono) {
        this.icono = icono;
    }

    public Categoria getCategoriaPadre() {
        return categoriaPadre;
    }

    public void setCategoriaPadre(Categoria categoriaPadre) {
        this.categoriaPadre = categoriaPadre;
    }

    public List<Categoria> getSubcategorias() {
        return subcategorias;
    }

    public void setSubcategorias(List<Categoria> subcategorias) {
        this.subcategorias = subcategorias;
    }

    public Set<Negocio> getNegocios() {
        return negocios;
    }

    public void setNegocios(Set<Negocio> negocios) {
        this.negocios = negocios;
    }

    // CONSTRUCTOR
    public Categoria() {

    }
}
