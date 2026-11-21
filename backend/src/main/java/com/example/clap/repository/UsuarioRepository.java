package com.example.clap.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.clap.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    boolean existsByCorreo(String correo);

    //Comprueba si existe un usuario con el correo indicado, excluyendo al usuario cuyo ID estamos actualizando.
    boolean existsByCorreoAndIdUsuarioNot(String correo, Integer idUsuario);

}
