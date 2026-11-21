package com.example.clap.exception;

//extends RuntimeException: crea una excepción personalizada que podemos lanzar cuando se produzca un error.
public class CorreoDuplicadoException extends RuntimeException{

    //CorreoDuplicadoException(String mensaje): es el constructor que recibe el mensaje del error.
    public CorreoDuplicadoException(String mensaje) {
        super(mensaje); //enenvía ese mensaje al constructor de RuntimeException, para que después podamos recuperarlo mediante getMessage().
    }

}
