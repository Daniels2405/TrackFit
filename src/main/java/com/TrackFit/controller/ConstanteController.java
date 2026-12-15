package com.TrackFit.controller;

import com.TrackFit.domain.Constante;
import com.TrackFit.service.ConstanteService;
import jakarta.validation.Valid;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/constante")
@RequiredArgsConstructor
public class ConstanteController {

    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var lista = constanteService.getConstantes();
        model.addAttribute("constantes", lista);
        model.addAttribute("totalConstantes", lista.size());
        model.addAttribute("constante", new Constante());
        return "constante/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Constante constante,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        var locale = LocaleContextHolder.getLocale();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("constante.error04", null, locale));
            return "redirect:/constante/listado";
        }
        try {
            constanteService.save(constante);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("accion.actualizado.ok", null, locale));
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("constante.error05", null, locale));
        }
        return "redirect:/constante/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idConstante, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "accion.eliminado.ok";
        try {
            constanteService.delete(idConstante);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "constante.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "constante.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "constante.error03";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(detalle, null, LocaleContextHolder.getLocale()));
        return "redirect:/constante/listado";
    }

    @GetMapping("/modificar/{idConstante}")
    public String modificar(@PathVariable("idConstante") Integer idConstante,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        try {
            Constante constante = constanteService.getConstante(idConstante);
            model.addAttribute("constante", constante);
            return "constante/modifica";
        } catch (NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("constante.error01", null, LocaleContextHolder.getLocale()));
            return "redirect:/constante/listado";
        }
    }
}
