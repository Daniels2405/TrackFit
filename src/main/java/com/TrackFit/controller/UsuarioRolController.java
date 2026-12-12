package com.TrackFit.controller;

import com.TrackFit.domain.Rol;
import com.TrackFit.domain.Usuario;
import com.TrackFit.service.UsuarioService;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/usuario_rol")
@RequiredArgsConstructor
public class UsuarioRolController {

    private final UsuarioService usuarioService;

    // 1. Endpoint para la vista inicial (sin usuario)
    @GetMapping("/mantenimiento")
    public String mantenimiento(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("rolesAsignados", Collections.emptyList());
        model.addAttribute("rolesDisponibles", Collections.emptyList());
        return "usuario_rol/mantenimiento";
    }

    // 2. Endpoint para buscar y mostrar roles
    @GetMapping("/buscar")
    public String buscarUsuario(@RequestParam("username") String username, Model model) {
        Usuario usuario = usuarioService.getUsuarioConRolesPorUsername(username).orElse(null);

        model.addAttribute("usuario", usuario);
        model.addAttribute("usernameBuscado", username);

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
                             @RequestParam("nombreRol") String nombreRol) {
        usuarioService.asignarRolPorUsername(username, nombreRol);
        return "redirect:/usuario_rol/buscar?username=" + username;
    }

    // 4. Endpoint para eliminar un rol
    @GetMapping("/eliminar")
    public String eliminarRol(@RequestParam("username") String username,
                              @RequestParam("idRol") Integer idRol) {
        usuarioService.eliminarRol(username, idRol);
        return "redirect:/usuario_rol/buscar?username=" + username;
    }
}
