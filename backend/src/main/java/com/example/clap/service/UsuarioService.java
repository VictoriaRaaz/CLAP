package com.example.clap.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.example.clap.dto.RegistroUsuarioDTO;
import com.example.clap.dto.UsuarioDTO;
import com.example.clap.entity.Negocio;
import com.example.clap.entity.Usuario;
import com.example.clap.exception.CorreoDuplicadoException;
import com.example.clap.repository.NegocioRepository;
import com.example.clap.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

//Utiliza UsuarioRepository para recuperar los registros de MySQL
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final NegocioRepository negocioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, NegocioRepository negocioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.negocioRepository = negocioRepository;
    }

    // Obtener todos los usuarios sin mostrar sus contraseñas
    public List<UsuarioDTO> listarUsuarios() {

        return usuarioRepository.findAll()// findAll() recupera todos los usuarios de MySQL.
                .stream()// stream() permite recorrer y transformar los elementos de la lista.
                .map(usuario -> new UsuarioDTO( // map() convierte cada objeto Usuario en un objeto UsuarioDTO.
                        usuario.getIdUsuario(),
                        usuario.getNombreUsuario(),
                        usuario.getCorreo(),
                        usuario.getRol()))
                .toList();// toList() devuelve una lista con todos los DTO creados.
    }

    // Obtener un usuario por su ID sin mostrar la contraseña
    // utiliza optional ya que puede ocurrir que solicitemos un usuario que no
    // exista
    public Optional<UsuarioDTO> obtenerUsuarioPorId(Integer id) {

        return usuarioRepository.findById(id)
                .map(usuario -> new UsuarioDTO(
                        usuario.getIdUsuario(),
                        usuario.getNombreUsuario(),
                        usuario.getCorreo(),
                        usuario.getRol()));
    }

    // Crear un nuevo usuario
    public UsuarioDTO crearUsuario(RegistroUsuarioDTO datos) {

        // Comprobar si el correo ya está registrado
        if (usuarioRepository.existsByCorreo(datos.getCorreo())) {
            throw new CorreoDuplicadoException(
                    "El correo electrónico ya está registrado");
        }

        // Crear un objeto Usuario
        Usuario usuario = new Usuario();

        // Asignar los datos recibidos
        usuario.setNombreUsuario(datos.getNombreUsuario());
        usuario.setCorreo(datos.getCorreo());
        usuario.setContrasena(datos.getContrasena());
        usuario.setRol("USUARIO");

        // Guardar el usuario en MySQL
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        // Devolver sus datos sin incluir la contraseña
        return new UsuarioDTO(
                usuarioGuardado.getIdUsuario(),
                usuarioGuardado.getNombreUsuario(),
                usuarioGuardado.getCorreo(),
                usuarioGuardado.getRol());
    }

    // Actualizar los datos de un usuario
    public Optional<UsuarioDTO> actualizarUsuario(Integer id, UsuarioDTO datos) {

        return usuarioRepository.findById(id).map(usuario -> {

            // Comprobar si el correo pertenece a otro usuario
            if (usuarioRepository.existsByCorreoAndIdUsuarioNot(
                    datos.getCorreo(), id)) {

                throw new CorreoDuplicadoException(
                        "El correo electrónico ya está registrado");
            }

            // Actualizar nombre y correo
            usuario.setNombreUsuario(datos.getNombreUsuario());
            usuario.setCorreo(datos.getCorreo());

            // Guardar los cambios en MySQL
            Usuario usuarioActualizado = usuarioRepository.save(usuario);

            // Devolver los datos actualizados sin contraseña
            return new UsuarioDTO(
                    usuarioActualizado.getIdUsuario(),
                    usuarioActualizado.getNombreUsuario(),
                    usuarioActualizado.getCorreo(),
                    usuarioActualizado.getRol());
        });
    }

    // Eliminar un usuario por su ID
    public boolean eliminarUsuario(Integer id) {

        // Comprobar si el usuario existe
        if (!usuarioRepository.existsById(id)) {
            return false;
        }

        // Eliminar el usuario de MySQL
        usuarioRepository.deleteById(id);

        return true;
    }

    // ----------------- RELACION N:M CON NEGOCIO (Favoritos)
    // --------------------------

    // Obtener los negocios favoritos de un usuario
    public Optional<Set<Negocio>> obtenerFavoritos(Integer idUsuario) {

        return usuarioRepository.findById(idUsuario)
                .map(usuario -> usuario.getFavoritos());
    }

    // Añadir un negocio a los favoritos de un usuario
    @Transactional
    public boolean agregarFavorito(Integer idUsuario, Integer idNegocio) {

        // Buscar el usuario y el negocio
        Optional<Usuario> usuario = usuarioRepository.findById(idUsuario);
        Optional<Negocio> negocio = negocioRepository.findById(idNegocio);

        // Comprobar que ambos existen
        if (usuario.isEmpty() || negocio.isEmpty()) {
            return false;
        }

        // Añadir el negocio a los favoritos del usuario
        usuario.get().getFavoritos().add(negocio.get());

        // Guardar la relación en MySQL
        usuarioRepository.save(usuario.get());

        return true;
    }

    // Eliminar un negocio de los favoritos de un usuario
    // IMPORTANTE: remove() modifica la relación N:M, no elimina el negocio de la
    // tabla negocio.
    @Transactional
    public boolean eliminarFavorito(Integer idUsuario, Integer idNegocio) {

        // Buscar el usuario y el negocio
        Optional<Usuario> usuario = usuarioRepository.findById(idUsuario);
        Optional<Negocio> negocio = negocioRepository.findById(idNegocio);

        // Comprobar que ambos existen
        if (usuario.isEmpty() || negocio.isEmpty()) {
            return false;
        }

        // Eliminar el negocio de los favoritos del usuario
        usuario.get().getFavoritos().remove(negocio.get());

        // Guardar los cambios en MySQL
        usuarioRepository.save(usuario.get());

        return true;
    }

}
