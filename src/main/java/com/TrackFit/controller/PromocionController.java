package com.TrackFit.controller;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.TrackFit.domain.Promocion;
import com.TrackFit.service.PromocionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controlador web para la administración de promociones y banners dinámicos del inicio.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/promocion")
public class PromocionController {

    private final PromocionService promocionService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var promociones = promocionService.getPromociones();
        model.addAttribute("promociones", promociones);
        model.addAttribute("totalPromociones", promociones.size());
        model.addAttribute("promocion", new Promocion());
        return "promocion/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Promocion promocion,
                          BindingResult bindingResult,
                          @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
                          RedirectAttributes redirectAttributes) {
        String tipo = "error";
        String mensaje = "form.datos.invalidos";

        if (!bindingResult.hasErrors()) {
            try {
                boolean esNueva = promocion.getIdPromocion() == null;
                promocionService.save(promocion, imagenFile);
                tipo = "todoOk";
                mensaje = esNueva ? "accion.guardado.ok" : "accion.actualizado.ok";
            } catch (IllegalArgumentException | IllegalStateException e) {
                tipo = "error";
                mensaje = e.getMessage() != null ? e.getMessage() : "error.general";
            } catch (Exception e) {
                tipo = "error";
                mensaje = "error.general";
            }
        }

        redirectAttributes.addFlashAttribute(tipo,
                messageSource.getMessage(mensaje, null, mensaje, LocaleContextHolder.getLocale()));
        return "redirect:/promocion/listado";
    }

    @PostMapping("/cambiar-estado")
    public String cambiarEstado(@RequestParam Integer idPromocion, RedirectAttributes redirectAttributes) {
        String tipo = "todoOk";
        String mensaje = "accion.actualizado.ok";

        try {
            promocionService.cambiarEstado(idPromocion);
        } catch (Exception e) {
            tipo = "error";
            mensaje = "error.general";
        }

        redirectAttributes.addFlashAttribute(tipo,
                messageSource.getMessage(mensaje, null, mensaje, LocaleContextHolder.getLocale()));
        return "redirect:/promocion/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idPromocion, RedirectAttributes redirectAttributes) {
        String tipo = "todoOk";
        String mensaje = "accion.eliminado.ok";

        try {
            promocionService.delete(idPromocion);
        } catch (IllegalArgumentException e) {
            tipo = "error";
            mensaje = e.getMessage() != null ? e.getMessage() : "error.general";
        } catch (Exception e) {
            tipo = "error";
            mensaje = "error.general";
        }

        redirectAttributes.addFlashAttribute(tipo,
                messageSource.getMessage(mensaje, null, mensaje, LocaleContextHolder.getLocale()));
        return "redirect:/promocion/listado";
    }
}
