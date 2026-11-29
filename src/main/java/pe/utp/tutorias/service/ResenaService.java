package pe.utp.tutorias.service;

import pe.utp.tutorias.model.Resena;

import java.util.List;

public interface ResenaService {

    /**
     * Registra la resena de una sesion. Solo la puede hacer el alumno dueno de
     * la reserva, cuando esta COMPLETADA y una sola vez. Actualiza el promedio
     * de calificacion del perfil del tutor.
     */
    Resena registrar(Integer idReserva, Integer idUsuarioAlumno, Integer calificacion, String comentario);

    List<Resena> listarPorPerfil(Integer idPerfil);

    boolean yaCalificada(Integer idReserva);
}
