package com.TrackFit.controller;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.TrackFit.domain.Usuario;
import com.TrackFit.service.RegistroService;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;
    private final MessageSource messageSource;

    @GetMapping("/nuevo")
    public String nuevo(Model model, Usuario usuario) {
        return "registro/nuevo";
    }

    @GetMapping("/recordar")
    public String recordar(Model model, Usuario usuario) {
        return "registro/recordar";
    }

    @PostMapping("/crearUsuario")
    public String crearUsuario(Model model, Usuario usuario) {
        try {
            registroService.crearUsuario(model, usuario);
        } catch (MessagingException | RuntimeException e) {
            var locale = LocaleContextHolder.getLocale();
            model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, locale));
            model.addAttribute("mensaje", messageSource.getMessage("registro.mensaje.error.correo", null, locale));
        }
        return "registro/salida";
    }

    @GetMapping("/activacion/{usuario}/{id}")
    public String activar(Model model,
                          @PathVariable("usuario") String usuario,
                          @PathVariable("id") String id) {
        registroService.activar(model, usuario, id);
        if (model.containsAttribute("usuario")) {
            return "registro/activa";
        } else {
            return "registro/salida";
        }
    }

    @PostMapping("/activar")
    public String activar(Usuario usuario, RedirectAttributes redirectAttributes) {
        registroService.activar(usuario);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("registro.activar.ok", null, LocaleContextHolder.getLocale()));
        return "redirect:/login";
    }

    @PostMapping("/recordarUsuario")
    public String recordarUsuario(Model model, Usuario usuario) {
        try {
            registroService.recordarUsuario(model, usuario);
        } catch (MessagingException | RuntimeException e) {
            var locale = LocaleContextHolder.getLocale();
            model.addAttribute("titulo", messageSource.getMessage("registro.recordar", null, locale));
            model.addAttribute("mensaje", messageSource.getMessage("registro.mensaje.error.correo", null, locale));
        }
        return "registro/salida";
    }
}
