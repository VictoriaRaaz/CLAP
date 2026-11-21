package com.example.clap.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.example.clap.entity.Categoria;
import com.example.clap.entity.Negocio;
import com.example.clap.repository.CategoriaRepository;
import com.example.clap.repository.NegocioRepository;

import jakarta.transaction.Transactional;

@Service
public class NegocioService {

    private final NegocioRepository negocioRepository; //para buscar y guardar negocios
    private final CategoriaRepository categoriaRepository; //para buscar las categorias que queremos asociar

    public NegocioService(NegocioRepository negocioRepository, CategoriaRepository categoriaRepository) {
        this.negocioRepository = negocioRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // Obtener todos los negocios
    public List<Negocio> listarNegocios() {
        return negocioRepository.findAll();
    }

    // Obtener un negocio por su ID
    // Este método busca un negocio por su ID en MySQL, y puede devolver dos
    // resultados:
    // Si existe, devuelve negocio. Si no existe, devuelve un Optional vacío.
    // Así se puede controlar lo que ocurre cuando alguien intenta consultar un
    // negocio inexistente.
    public Optional<Negocio> obtenerNegocioPorId(Integer id) {
        return negocioRepository.findById(id);
    }

    // Crear un nuevo negocio
    public Negocio crearNegocio(Negocio negocio) {
        return negocioRepository.save(negocio);
    }

    // Actualizar un negocio existente
    // Lo que hace este método es buscar el negocio
    // Actualiza los datos que se deseen cambiar
    // Y guarda los cambios en MySQL
    // En el caso de que el negoico no exista, devuelve un Optional vacio
    public Optional<Negocio> actualizarNegocio(Integer id, Negocio datos) {

        return negocioRepository.findById(id).map(negocio -> {

            negocio.setNombreNegocio(datos.getNombreNegocio());
            negocio.setDescripcion(datos.getDescripcion());
            negocio.setDireccion(datos.getDireccion());
            negocio.setTelefono(datos.getTelefono());
            negocio.setWeb(datos.getWeb());
            negocio.setHorario(datos.getHorario());
            negocio.setParking(datos.getParking());
            negocio.setAccesoPmr(datos.getAccesoPmr());
            negocio.setImagenPortada(datos.getImagenPortada());
            negocio.setLatitud(datos.getLatitud());
            negocio.setLongitud(datos.getLongitud());

            return negocioRepository.save(negocio);
        });
    }

    // Eliminar un negocio por su ID
    public boolean eliminarNegocio(Integer id) {

        if (!negocioRepository.existsById(id)) { // existsById: comprueba si existe el negocio
            return false;
        }

        negocioRepository.deleteById(id);// deleteById: elimina el negocio de MySQL
        return true;
    }

    //----------------- RELACION N:M CON CATEGORIA --------------------------

    // Obtener las categorías asociadas a un negocio
    public Optional<Set<Categoria>> obtenerCategoriasDeNegocio(Integer id) {//permite distinguir entre un negocio y existente y uno inexistente
        return negocioRepository.findById(id)//busca el negocio en MySQL
                .map(Negocio::getCategorias);//obtiene las categorias asociadas al negocio
    }



    // Asociar una categoría existente a un negocio
    @Transactional //permite realizar estas operaciones dentro de una misma transaccion
    public boolean asociarCategoria(Integer idNegocio, Integer idCategoria) {

        Optional<Negocio> negocioOptional = negocioRepository.findById(idNegocio);
        Optional<Categoria> categoriaOptional = categoriaRepository.findById(idCategoria);

        // Comprobar que existen el negocio y la categoría
        if (negocioOptional.isEmpty() || categoriaOptional.isEmpty()) {
            return false;
        }

        Negocio negocio = negocioOptional.get();
        Categoria categoria = categoriaOptional.get();

        // Añadir la categoría al negocio
        negocio.getCategorias().add(categoria);

        // Guardar los cambios
        negocioRepository.save(negocio);

        return true;
    }


    // Eliminar una categoría asociada a un negocio
    @Transactional
    public boolean eliminarCategoriaDeNegocio(Integer idNegocio, Integer idCategoria) {

        Optional<Negocio> negocioOptional = negocioRepository.findById(idNegocio);
        Optional<Categoria> categoriaOptional = categoriaRepository.findById(idCategoria);

        // Comprobar que existen ambos registros
        if (negocioOptional.isEmpty() || categoriaOptional.isEmpty()) {
            return false;
        }

        Negocio negocio = negocioOptional.get();
        Categoria categoria = categoriaOptional.get();

        // Eliminar la asociación
        boolean eliminada = negocio.getCategorias().remove(categoria);
        //Utiliza remove() para quitar la categoria del conjunto asociado al negocio
        //este métdo devuelve true si encontrço y eliminó la categoría del conjunto.
        //En el caso contrario, devuelve false

        if (!eliminada) {
            return false;
        }

        // Guardar los cambios
        negocioRepository.save(negocio);

        return true;
    }



    // PUT: sustituir las categorías asociadas a un negocio
    @Transactional
    public boolean actualizarCategoriasDeNegocio(
            Integer idNegocio, Set<Integer> idsCategorias) {

        Optional<Negocio> negocioOptional = negocioRepository.findById(idNegocio);

        // Comprobar que existe el negocio
        if (negocioOptional.isEmpty() || idsCategorias == null) {
            return false;
        }

        // Buscar las categorías indicadas
        List<Categoria> categorias = categoriaRepository.findAllById(idsCategorias);

        // Comprobar que existen todas las categorías
        if (categorias.size() != idsCategorias.size()) {
            return false;
        }

        Negocio negocio = negocioOptional.get();

        // Quitar las asociaciones anteriores
        negocio.getCategorias().clear();

        // Añadir las nuevas categorías
        negocio.getCategorias().addAll(categorias);

        // Guardar los cambios
        negocioRepository.save(negocio);

        return true;
    }
}
