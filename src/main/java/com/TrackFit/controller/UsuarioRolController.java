package com.TrackFit.controller;

import com.TrackFit.domain.Rol;
import com.TrackFit.domain.Usuario;
import com.TrackFit.service.UsuarioService;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuario_rol")
@RequiredArgsConstructor
public class UsuarioRolController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // 1. Endpoint para la vista inicial (sin usuario)
    @GetMapping("/mantenimiento")
    public String mantenimiento(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("rolesAsignados", Collections.emptyList());
        model.addAttribute("rolesDisponibles", Collections.emptyList());
        model.addAttribute("usuariosLista", usuarioService.getUsuarios(false));
        return "usuario_rol/mantenimiento";
    }

    // 2. Endpoint para buscar y mostrar roles
    @GetMapping("/buscar")
    public String buscarUsuario(@RequestParam("username") String username, Model model) {
        Usuario usuario = usuarioService.getUsuarioConRolesPorUsername(username).orElse(null);

        model.addAttribute("usuario", usuario);
        model.addAttribute("usernameBuscado", username);
        model.addAttribute("usuariosLista", usuarioService.getUsuarios(false));

        if (usuario != null) {
            List<Rol> rolesAsignados = usuario.getRoles() != null ? usuario.getRoles() : Collections.emptyList();
            List<String> todosRolesNombres = usuarioService.getRolesNombres();

            List<String> rolesDisponibles = todosRolesNombres.stream()
                    .filter(rolNombre -> rolesAsignados.stream()
                            .noneMatch(rolAsignado -> rolAsignado.getRol().equals(rolNombre)))
                    .toList();

            model.addAttribute("rolesAsignados", rolesAsignados);
            model.addAttribute("rolesDisponibles", rolesDisponibles);
        } else {
            model.addAttribute("rolesAsignados", Collections.emptyList());
            model.addAttribute("rolesDisponibles", Collections.emptyList());
        }

        return "usuario_rol/mantenimiento";
    }

    // 3. Endpoint para agregar un rol
    @GetMapping("/agregar")
    public String agregarRol(@RequestParam("username") String username,
                             @RequestParam("nombreRol") String nombreRol,
                             RedirectAttributes redirectAttributes) {
        usuarioService.asignarRolPorUsername(username, nombreRol);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("role.agregado.ok", null, LocaleContextHolder.getLocale()));
        redirectAttributes.addAttribute("username", username);
        return "redirect:/usuario_rol/buscar";
    }

    // 4. Endpoint para eliminar un rol
    @GetMapping("/eliminar")
    public String eliminarRol(@RequestParam("username") String username,
                              @RequestParam("idRol") Integer idRol,
                              RedirectAttributes redirectAttributes) {
        usuarioService.eliminarRol(username, idRol);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("role.eliminado.ok", null, LocaleContextHolder.getLocale()));
        redirectAttributes.addAttribute("username", username);
        return "redirect:/usuario_rol/buscar";
    }
}
