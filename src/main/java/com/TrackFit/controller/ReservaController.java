/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrackFit.controller;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.TrackFit.domain.Horario;
import com.TrackFit.domain.Reserva;
import com.TrackFit.service.ClienteService;
import com.TrackFit.service.HorarioService;
import com.TrackFit.service.ReservaService;
import com.TrackFit.service.UsuarioService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/reserva")
public class ReservaController {

    private final ReservaService reservaService;
    private final ClienteService clienteService;
    private final HorarioService horarioService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // HU11: actividades disponibles para el cliente + sus reservas
    @GetMapping("/disponibles")
    public String disponibles(@RequestParam(value = "cedula", required = false) String cedula,
                              Authentication authentication,
                              Model model) {

        boolean puedeElegirCliente = usuarioService.tieneAlgunRol(authentication, "ADMINISTRADOR", "RECEPCION");
        if (puedeElegirCliente) {
            model.addAttribute("clientes", clienteService.getClientes(true));
        } else {
            cedula = usuarioService.getCedulaPorAuthentication(authentication);
        }
        model.addAttribute("cedula", cedula);

        if (cedula != null && !cedula.isBlank()) {
            List<Horario> horarios = reservaService.getHorariosDisponibles(cedula);

            model.addAttribute("membresia", reservaService.getMembresiaVigente(cedula).orElse(null));
            model.addAttribute("horarios", horarios);
            model.addAttribute("cupos", reservaService.getCuposDisponibles(horarios));
            List<Reserva> misReservas = reservaService.getReservasCliente(cedula);
            model.addAttribute("misReservas", misReservas);
            // HU13: reservas que todavía se pueden cancelar
            model.addAttribute("cancelables", reservaService.getReservasCancelables(misReservas));
        }
        return "reserva/disponibles";
    }

    // HU12: el cliente reserva un espacio
    @PostMapping("/reservar")
    public String reservar(@RequestParam(value = "cedula", required = false) String cedula,
                           @RequestParam(value = "idHorario", required = false) Integer idHorario,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        if (!usuarioService.tieneAlgunRol(authentication, "ADMINISTRADOR", "RECEPCION")) {
            cedula = usuarioService.getCedulaPorAuthentication(authentication);
        }
        try {
            reservaService.reservar(cedula, idHorario);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("reserva.ok", null, LocaleContextHolder.getLocale()));
        } catch (IllegalArgumentException e) {
            // El Service ya manda el texto listo
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("error.general", null, LocaleContextHolder.getLocale()));
        }

        if (cedula != null) {
            redirectAttributes.addAttribute("cedula", cedula);
        }
        return "redirect:/reserva/disponibles";
    }

    // HU14: consultar los clientes inscritos en una sesión (horario) de una actividad
    @GetMapping("/inscritos")
    public String inscritos(@RequestParam(value = "idHorario", required = false) Integer idHorario,
                            Model model) {

        // Sesiones para el selector, de la más reciente a la más antigua
        List<Horario> horarios = new ArrayList<>(horarioService.getHorarios());
        horarios.sort(Comparator.comparing(Horario::getFecha)
                .thenComparing(Horario::getHoraInicio)
                .reversed());
        model.addAttribute("horarios", horarios);
        model.addAttribute("idHorario", idHorario);

        if (idHorario != null) {
            Horario horario = horarioService.getHorario(idHorario);
            if (horario == null) {
                model.addAttribute("error",
                        messageSource.getMessage("inscritos.horario.no.existe", null, LocaleContextHolder.getLocale()));
            } else {
                model.addAttribute("horario", horario);
                model.addAttribute("inscritos", reservaService.getInscritos(idHorario));
                model.addAttribute("disponibles", horarioService.getEspaciosDisponibles(horario));
            }
        }
        return "reserva/inscritos";
    }

    // HU13: el cliente cancela una reserva
    @PostMapping("/cancelar")
    public String cancelar(@RequestParam(value = "cedula", required = false) String cedula,
                           @RequestParam(value = "idReserva", required = false) Integer idReserva,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        if (!usuarioService.tieneAlgunRol(authentication, "ADMINISTRADOR", "RECEPCION")) {
            cedula = usuarioService.getCedulaPorAuthentication(authentication);
        }
        try {
            reservaService.cancelar(cedula, idReserva);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("reserva.cancelada.ok", null, LocaleContextHolder.getLocale()));
        } catch (IllegalArgumentException e) {
            // El Service ya manda el texto traducido
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("error.general", null, LocaleContextHolder.getLocale()));
        }

        if (cedula != null) {
            redirectAttributes.addAttribute("cedula", cedula);
        }
        return "redirect:/reserva/disponibles";
    }
}
