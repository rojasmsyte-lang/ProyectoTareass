package com.ejemplos.ProyectoTareas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TareaRepositorio extends JpaRepository<Tarea, Long>
{
    Optional<Tarea> findFirsByTitulo (String titulo);
}
