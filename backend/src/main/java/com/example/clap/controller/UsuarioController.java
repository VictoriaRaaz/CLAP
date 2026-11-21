package com.example.clap.controller;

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
import org.springframework.web.bind.annotation.RestController;

import com.example.clap.dto.RegistroUsuarioDTO;
import com.example.clap.dto.UsuarioDTO;
import com.example.clap.entity.Negocio;
import com.example.clap.service.UsuarioService;

import jakarta.validation.Valid;

@RestController // indica que esta clase gestiona peticiones HTTP.
@RequestMapping("/api/usuarios") // establece la ruta principal.
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Registrar un nuevo usuario
    @PostMapping // recibe peticiones POST.
    public ResponseEntity<UsuarioDTO> crearUsuario(                              
            @Valid @RequestBody RegistroUsuarioDTO datos) { // @RequestBody: convierte el JSON recibido en un objeto RegistroUsuarioDTO.

            UsuarioDTO nuevoUsuario = usuarioService.crearUsuario(datos);

            return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
            // HttpStatus.CREATED: devuelve 201 Created cuando el usuario se registra correctamente.
    }

    // Actualizar un usuario por su ID
    @PutMapping("/{id}") // permite recibir peticiones PUT
    public ResponseEntity<UsuarioDTO> actualizarUsuario(
            @PathVariable Integer id, // @PathVariable obtiene el ID de la URL.
            @Valid @RequestBody UsuarioDTO datos) {// @RequestBody recibe los datos que queremos modificar.

            return usuarioService.actualizarUsuario(id, datos)// usuarioService.actualizarUsuario(id, datos) llama al servicio.
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
            // Si existe el usuario, devuelve 200 OK con los datos actualizados.
            // Si no existe, devuelve 404 Not Found.
    }

    // Eliminar un usuario por su ID
    @DeleteMapping("/{id}") // @DeleteMapping("/{id}") recibe una petición DELETE con el ID del usuario.
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Integer id) { // @PathVariable obtiene el ID de la URL.

        // usuarioService.eliminarUsuario(id) intenta eliminarlo de MySQL.
        // Si se elimina correctamente, devuelve 204 No Content.
        // Si no existe, devuelve 404 Not Found.
        boolean eliminado = usuarioService.eliminarUsuario(id);

        if (eliminado) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    // ----------------- RELACION N:M CON NEGOCIO (Favoritos)
    // --------------------------

    // Obtener los negocios favoritos de un usuario
    @GetMapping("/{idUsuario}/favoritos") // @GetMapping("/{idUsuario}/favoritos") define la ruta para consultar
                                          // favoritos.
    public ResponseEntity<Set<Negocio>> obtenerFavoritos(
            @PathVariable Integer idUsuario) { // @PathVariable obtiene el ID del usuario.

        // usuarioService.obtenerFavoritos(idUsuario) busca sus negocios favoritos.
        // Si existe el usuario, devuelve 200 OK con sus favoritos, aunque la lista esté
        // vacía.
        // Si no existe, devuelve 404 Not Found.
        return usuarioService.obtenerFavoritos(idUsuario)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Añadir un negocio a los favoritos de un usuario
    @PostMapping("/{idUsuario}/favoritos/{idNegocio}") // @PostMapping define la ruta para añadir un favorito.
    public ResponseEntity<Void> agregarFavorito(
            @PathVariable Integer idUsuario, // @PathVariable obtiene los identificadores del usuario y del negocio.
            @PathVariable Integer idNegocio) {

        // agregarFavorito() llama al método que acabo de implementar en el servicio.
        // Si ambos registros existen, devuelve 204 No Content.
        // Si alguno no existe, devuelve 404 Not Found.
        boolean agregado = usuarioService.agregarFavorito(idUsuario, idNegocio);

        if (agregado) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    // Eliminar un negocio de los favoritos de un usuario
    // @DeleteMapping define la ruta para eliminar un favorito.
    @DeleteMapping("/{idUsuario}/favoritos/{idNegocio}")
    public ResponseEntity<Void> eliminarFavorito(
            // @PathVariable obtiene los identificadores del usuario y del negocio.
            @PathVariable Integer idUsuario,
            @PathVariable Integer idNegocio) {

        // eliminarFavorito() llama al servicio.
        // Si ambos registros existen, devuelve 204 No Content.
        // Si alguno no existe, devuelve 404 Not Found.
        boolean eliminado = usuarioService.eliminarFavorito(idUsuario, idNegocio);

        if (eliminado) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

}
