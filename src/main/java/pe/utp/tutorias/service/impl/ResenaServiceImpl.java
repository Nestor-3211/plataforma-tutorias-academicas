package pe.utp.tutorias.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.tutorias.dao.PerfilTutorDAO;
import pe.utp.tutorias.dao.ReservaDAO;
import pe.utp.tutorias.dao.ResenaDAO;
import pe.utp.tutorias.model.EstadoReserva;
import pe.utp.tutorias.model.PerfilTutor;
import pe.utp.tutorias.model.Reserva;
import pe.utp.tutorias.model.Resena;
import pe.utp.tutorias.service.ResenaService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Implementa el proceso BPM "Calificar y dejar resena": valida las reglas
 * de negocio y recalcula la calificacion promedio del tutor.
 */
@Service
public class ResenaServiceImpl implements ResenaService {

    private static final Logger log = LoggerFactory.getLogger(ResenaServiceImpl.class);
    private static final int COMENTARIO_MAX = 500;

    private final ResenaDAO resenaDAO;
    private final ReservaDAO reservaDAO;
    private final PerfilTutorDAO perfilTutorDAO;

    public ResenaServiceImpl(ResenaDAO resenaDAO, ReservaDAO reservaDAO, PerfilTutorDAO perfilTutorDAO) {
        this.resenaDAO = resenaDAO;
        this.reservaDAO = reservaDAO;
        this.perfilTutorDAO = perfilTutorDAO;
    }

    @Override
    @Transactional
    public Resena registrar(Integer idReserva, Integer idUsuarioAlumno, Integer calificacion, String comentario) {
        if (calificacion == null || calificacion < 1 || calificacion > 5) {
            throw new IllegalArgumentException("La calificacion debe estar entre 1 y 5.");
        }
        String texto = StringUtils.trimToNull(comentario);
        if (texto != null && texto.length() > COMENTARIO_MAX) {
            throw new IllegalArgumentException("El comentario no puede superar " + COMENTARIO_MAX + " caracteres.");
        }
        Reserva reserva = reservaDAO.findById(idReserva)
                .orElseThrow(() -> new NoSuchElementException("Reserva no encontrada: " + idReserva));

        if (!reserva.getAlumno().getIdUsuario().equals(idUsuarioAlumno)) {
            throw new IllegalStateException("Esta reserva no te pertenece.");
        }
        if (reserva.getEstado() != EstadoReserva.COMPLETADA) {
            throw new IllegalStateException("Solo puedes calificar una sesion que ya fue completada.");
        }
        if (resenaDAO.existsByReserva_IdReserva(idReserva)) {
            throw new IllegalStateException("Esta sesion ya fue calificada.");
        }

        Resena resena = new Resena();
        resena.setReserva(reserva);
        resena.setCalificacion(calificacion);
        resena.setComentario(texto);
        Resena guardada = resenaDAO.save(resena);

        actualizarPromedio(reserva.getPerfilTutor());
        log.info("Resena registrada para la reserva #{}: calificacion={}", idReserva, calificacion);
        return guardada;
    }

    /** Recalcula y guarda el promedio (2 decimales) del perfil del tutor. */
    private void actualizarPromedio(PerfilTutor perfil) {
        Double promedio = resenaDAO.promedioPorPerfil(perfil.getIdPerfil());
        BigDecimal valor = promedio == null
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(promedio).setScale(2, RoundingMode.HALF_UP);
        perfil.setCalificacionProm(valor);
        perfilTutorDAO.save(perfil);
    }

    @Override
    public List<Resena> listarPorPerfil(Integer idPerfil) {
        return resenaDAO.findByReserva_PerfilTutor_IdPerfilOrderByFechaDesc(idPerfil);
    }

    @Override
    public boolean yaCalificada(Integer idReserva) {
        return resenaDAO.existsByReserva_IdReserva(idReserva);
    }
}
