package com.ejemplos.ProyectoTareas;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TareaServicio {

    private final TareaRepositorio tareasRepositorio;

    @Autowired
    public TareaServicio(TareaRepositorio tareasRepositorio) {
        this.tareasRepositorio = tareasRepositorio;
    }

    public List<Tarea> findAll() {
        return tareasRepositorio.findAll();
    }

    public void save(Tarea tarea) {
        tareasRepositorio.save(tarea);
    }

    public void delete(Long idTarea) {
        tareasRepositorio.deleteById(idTarea);
    }

    // Método para encontrar una tarea por su id
    public Tarea findById(Long idTarea) {
        return tareasRepositorio.findById(idTarea)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
    }

    // Método para actualizar una tarea existente
    public void update(Long idTarea, Tarea tareaActualizada) {
        Optional<Tarea> tareaExistente = tareasRepositorio.findById(idTarea);
        if (tareaExistente.isPresent()) {
            Tarea tarea = tareaExistente.get();
            tarea.setTitulo(tareaActualizada.getTitulo());
            tarea.setDescripcion(tareaActualizada.getDescripcion());
            tarea.setRealizada(tareaActualizada.getRealizada());
            tareasRepositorio.save(tarea);
        }
    }
}