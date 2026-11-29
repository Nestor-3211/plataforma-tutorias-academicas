package pe.utp.tutorias.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.utp.tutorias.model.Reserva;
import pe.utp.tutorias.model.Usuario;
import pe.utp.tutorias.service.PerfilTutorService;
import pe.utp.tutorias.service.ReservaService;
import pe.utp.tutorias.service.ResenaService;
import pe.utp.tutorias.service.UsuarioService;

/** BPM "Calificar y dejar resena" y consulta de las resenas de un tutor. */
@Controller
public class ResenaController {

    private final ResenaService resenaService;
    private final ReservaService reservaService;
    private final PerfilTutorService perfilTutorService;
    private final UsuarioService usuarioService;

    public ResenaController(ResenaService resenaService, ReservaService reservaService,
                            PerfilTutorService perfilTutorService, UsuarioService usuarioService) {
        this.resenaService = resenaService;
        this.reservaService = reservaService;
        this.perfilTutorService = perfilTutorService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/resena/nueva")
    public String formulario(@RequestParam Integer idReserva, HttpSession session, Model model) {
        Usuario alumno = AuthController.usuarioRequerido(session, usuarioService);
        Reserva reserva = reservaService.obtener(idReserva);
        if (!reserva.getAlumno().getIdUsuario().equals(alumno.getIdUsuario())) {
            throw new IllegalStateException("Esta reserva no te pertenece.");
        }
        model.addAttribute("reserva", reserva);
        return "resena-form";
    }

    @PostMapping("/resena")
    public String guardar(@RequestParam Integer idReserva,
                          @RequestParam Integer calificacion,
                          @RequestParam(required = false) String comentario,
                          HttpSession session, Model model) {
        Usuario alumno = AuthController.usuarioRequerido(session, usuarioService);
        try {
            resenaService.registrar(idReserva, alumno.getIdUsuario(), calificacion, comentario);
            return "redirect:/mis-reservas";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("reserva", reservaService.obtener(idReserva));
            return "resena-form";
        }
    }

    @GetMapping("/resenas/tutor/{idPerfil}")
    public String resenasDeTutor(@PathVariable Integer idPerfil, HttpSession session, Model model) {
        AuthController.usuarioRequerido(session, usuarioService);
        model.addAttribute("perfil", perfilTutorService.obtener(idPerfil));
        model.addAttribute("resenas", resenaService.listarPorPerfil(idPerfil));
        return "resenas-tutor";
    }
}
