package pe.utp.tutorias.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.utp.tutorias.model.Resena;

import java.util.List;

/** Acceso a datos de las resenas (patron DAO). */
public interface ResenaDAO extends JpaRepository<Resena, Integer> {

    boolean existsByReserva_IdReserva(Integer idReserva);

    List<Resena> findByReserva_PerfilTutor_IdPerfilOrderByFechaDesc(Integer idPerfil);

    /** Promedio de calificaciones de un perfil de tutor (null si no tiene resenas). */
    @Query("SELECT AVG(r.calificacion) FROM Resena r WHERE r.reserva.perfilTutor.idPerfil = :idPerfil")
    Double promedioPorPerfil(@Param("idPerfil") Integer idPerfil);
}
