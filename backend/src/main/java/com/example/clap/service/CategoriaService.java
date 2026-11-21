package com.example.clap.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.clap.entity.Categoria;
import com.example.clap.repository.CategoriaRepository;

@Service 
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository){
        this.categoriaRepository = categoriaRepository;
    }

    //Obtener todas las categorias
    public List<Categoria> listarCategorias(){
        return categoriaRepository.findAll();
    }


    // Obtener una categoría por su ID
    public Optional<Categoria> obtenerCategoriaPorId(Integer id) {
        return categoriaRepository.findById(id);
    }


    // Crear una nueva categoría
    public Categoria crearCategoria(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }



    // Actualizar una categoría existente
    public Optional<Categoria> actualizarCategoria(Integer id, Categoria datos) {

        return categoriaRepository.findById(id).map(categoria -> {

            categoria.setNombreCategoria(datos.getNombreCategoria());
            categoria.setDescripcionCategoria(datos.getDescripcionCategoria());
            categoria.setImagenPortadaCategoria(datos.getImagenPortadaCategoria());
            categoria.setIcono(datos.getIcono());

            return categoriaRepository.save(categoria);
        });
    }
    

    // Eliminar una categoría por su ID
    public boolean eliminarCategoria(Integer id) {

        // Comprobar si existe
        if (!categoriaRepository.existsById(id)) {
            return false;
        }

        // Eliminar la categoría de MySQL
        categoriaRepository.deleteById(id);

        return true;
    }


}
