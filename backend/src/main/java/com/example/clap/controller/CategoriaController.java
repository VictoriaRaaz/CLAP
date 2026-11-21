package com.example.clap.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.clap.entity.Categoria;
import com.example.clap.service.CategoriaService;

import jakarta.validation.Valid;

@RestController //indica que la clase atiende peticiones HTTP
@RequestMapping("/api/categorias")//Define la ruta
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService){
        this.categoriaService = categoriaService;
    }

    //GET: obtener todas las categorias
    //@GetMapping: permite consultar todas las categorías
    @GetMapping 
    public List<Categoria> listarCategorias(){
        return categoriaService.listarCategorias(); //obtiene los datos mediante el servicio
    }


    // GET: obtener una categoría por su ID
    @GetMapping("/{id}")//@GetMapping("/{id}") permite consultar una categoría concreta.
    public ResponseEntity<Categoria> obtenerCategoriaPorId(
            @PathVariable Integer id) { //@PathVariable recoge el ID de la URL.
                                        //El servicio busca la categoría en MySQL.
                                        //Si existe, devuelve 200 OK; si no existe, 404 Not Found.
        return categoriaService.obtenerCategoriaPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    // POST: crear una nueva categoría
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categoria crearCategoria(@Valid @RequestBody Categoria categoria) {
        return categoriaService.crearCategoria(categoria);
    }


    // PUT: actualizar una categoría por su ID
    @PutMapping("/{id}")
    public ResponseEntity<Categoria> actualizarCategoria(
            @PathVariable Integer id,
            @Valid @RequestBody Categoria datos) {

        return categoriaService.actualizarCategoria(id, datos)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    // DELETE: eliminar una categoría por su ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Integer id) {

        if (categoriaService.eliminarCategoria(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }



}
