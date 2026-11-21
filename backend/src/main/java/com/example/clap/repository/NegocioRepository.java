package com.example.clap.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.clap.entity.Negocio;

//JpaRepository<Negocio, Integer> indica que: Negocio, es la entidad con la que vamos a trabajar
//E Integer es el tipo de su clave primaria
public interface NegocioRepository extends JpaRepository<Negocio, Integer> {


}
