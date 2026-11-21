package com.example.clap.controller;

import java.util.List;
import java.util.Set;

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
import com.example.clap.entity.Negocio;
import com.example.clap.service.NegocioService;

import jakarta.validation.Valid;

@RestController // indica que la clase recibe peticiones HTTP y devuelve datos
@RequestMapping("/api/negocios") // establece la direccion de nuestro endpoint
public class NegocioController {

    private final NegocioService negocioService;

    public NegocioController(NegocioService negocioService) {
        this.negocioService = negocioService;
    }

    // GET: obtener todos los negocios
    @GetMapping // indica que el metodo responde a peticiones GET
    public List<Negocio> listarNegocios() {
        return negocioService.listarNegocios();
    }

    // GET: obtener un negocio por su ID
    @GetMapping("/{id}")
    public ResponseEntity<Negocio> obtenerNegocioPorId(@PathVariable Integer id) {
        return negocioService.obtenerNegocioPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST: crear un negocio
    @PostMapping // indica que recibimos una petición por HTTP POST
    @ResponseStatus(HttpStatus.CREATED) // devuelve 201 Created cuando se crea correctamente
    public Negocio crearNegocio(@Valid @RequestBody Negocio negocio) { // @RequestBody: convierte el JSON recibido en un objeto Negocio.
        return negocioService.crearNegocio(negocio);
    }
    //@Valid: indica a Spring Boot uqe debe comprobar la regla estaablecida, cuando reciba el JSON.

    // PUT: actualizar un negocio por su ID
    @PutMapping("/{id}")
    public ResponseEntity<Negocio> actualizarNegocio(
            @PathVariable Integer id,
            @Valid @RequestBody Negocio datos) {

        return negocioService.actualizarNegocio(id, datos)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE: eliminar un negocio por su ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNegocio(@PathVariable Integer id) {

        if (negocioService.eliminarNegocio(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }


    //----------------- RELACION N:M CON CATEGORIA --------------------------

    // GET: obtener las categorías asociadas a un negocio
    @GetMapping("/{id}/categorias")//creamos una ruta que permitirá consultar las categorias de un negocio determinado
    public ResponseEntity<Set<Categoria>> obtenerCategoriasDeNegocio(
            @PathVariable Integer id) {

        return negocioService.obtenerCategoriasDeNegocio(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }



    // POST: asociar una categoría a un negocio
    @PostMapping("/{idNegocio}/categorias/{idCategoria}")
    public ResponseEntity<Void> asociarCategoria(
            @PathVariable Integer idNegocio,
            @PathVariable Integer idCategoria) {

        if (negocioService.asociarCategoria(idNegocio, idCategoria)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }


    // DELETE: quitar una categoría de un negocio
    @DeleteMapping("/{idNegocio}/categorias/{idCategoria}")
    public ResponseEntity<Void> eliminarCategoriaDeNegocio(
            @PathVariable Integer idNegocio,
            @PathVariable Integer idCategoria) {

        if (negocioService.eliminarCategoriaDeNegocio(idNegocio, idCategoria)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }


    // PUT: sustituir las categorías asociadas a un negocio
    @PutMapping("/{idNegocio}/categorias")
    public ResponseEntity<Void> actualizarCategoriasDeNegocio(
            @PathVariable Integer idNegocio,
            @RequestBody Set<Integer> idsCategorias) {

        if (negocioService.actualizarCategoriasDeNegocio(
                idNegocio, idsCategorias)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.badRequest().build();
    }
}
