package pe.utp.tutorias.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.utp.tutorias.dao.PerfilTutorDAO;
import pe.utp.tutorias.dao.ReservaDAO;
import pe.utp.tutorias.dao.ResenaDAO;
import pe.utp.tutorias.model.*;
import pe.utp.tutorias.service.impl.ResenaServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas unitarias del proceso "Calificar y dejar resena". */
class ResenaServiceImplTest {

    private ResenaDAO resenaDAO;
    private ReservaDAO reservaDAO;
    private PerfilTutorDAO perfilTutorDAO;
    private ResenaServiceImpl servicio;

    private PerfilTutor perfil;
    private Reserva reserva;

    @BeforeEach
    void setUp() {
        resenaDAO = mock(ResenaDAO.class);
        reservaDAO = mock(ReservaDAO.class);
        perfilTutorDAO = mock(PerfilTutorDAO.class);
        servicio = new ResenaServiceImpl(resenaDAO, reservaDAO, perfilTutorDAO);

        Usuario tutor = new Usuario();
        tutor.setIdUsuario(1);
        Usuario alumno = new Usuario();
        alumno.setIdUsuario(2);

        perfil = new PerfilTutor();
        perfil.setIdPerfil(10);
        perfil.setUsuario(tutor);

        reserva = new Reserva();
        reserva.setIdReserva(100);
        reserva.setPerfilTutor(perfil);
        reserva.setAlumno(alumno);
        reserva.setHorario(LocalDateTime.now().minusDays(1));
        reserva.setEstado(EstadoReserva.COMPLETADA);

        when(reservaDAO.findById(100)).thenReturn(Optional.of(reserva));
        when(resenaDAO.save(any(Resena.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void registrarGuardaLaResenaYActualizaElPromedioDelTutor() {
        when(resenaDAO.promedioPorPerfil(10)).thenReturn(4.5);

        Resena r = servicio.registrar(100, 2, 5, "  Muy buena explicacion  ");

        assertEquals(5, r.getCalificacion());
        assertEquals("Muy buena explicacion", r.getComentario()); // se limpia con StringUtils
        assertEquals(new BigDecimal("4.50"), perfil.getCalificacionProm());
        verify(perfilTutorDAO).save(perfil);
    }

    @Test
    void elComentarioVacioSeGuardaComoNulo() {
        when(resenaDAO.promedioPorPerfil(10)).thenReturn(4.0);

        Resena r = servicio.registrar(100, 2, 4, "   ");

        assertNull(r.getComentario());
    }

    @Test
    void calificacionFueraDeRangoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(100, 2, 0, "x"));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(100, 2, 6, "x"));
        verify(resenaDAO, never()).save(any(Resena.class));
    }

    @Test
    void noSePuedeCalificarUnaSesionNoCompletada() {
        reserva.setEstado(EstadoReserva.CONFIRMADA);

        assertThrows(IllegalStateException.class, () -> servicio.registrar(100, 2, 5, "x"));
        verify(resenaDAO, never()).save(any(Resena.class));
    }

    @Test
    void soloElAlumnoDuenoDeLaReservaPuedeCalificar() {
        assertThrows(IllegalStateException.class, () -> servicio.registrar(100, 999, 5, "x"));
        verify(resenaDAO, never()).save(any(Resena.class));
    }

    @Test
    void noSePuedeCalificarDosVecesLaMismaSesion() {
        when(resenaDAO.existsByReserva_IdReserva(100)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> servicio.registrar(100, 2, 5, "x"));
        verify(resenaDAO, never()).save(any(Resena.class));
    }
}
