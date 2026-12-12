package com.TrackFit.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.TrackFit.domain.Rol;
import com.TrackFit.domain.Usuario;
import com.TrackFit.repository.RolRepository;
import com.TrackFit.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio para la administración general de usuarios del sistema (HU01).
 * 
 * @author danie
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios(boolean activo) {
        if (activo) {
            return usuarioRepository.findByActivoTrue();
        } else {
            return usuarioRepository.findAll();
        }
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(String cedula) {
        return usuarioRepository.findById(cedula);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsernameYPassword(String username, String password) {
        return usuarioRepository.findByUsernameAndPassword(username, password);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsernameOCorreo(String username, String correo) {
        return usuarioRepository.findByUsernameOrCorreo(username, correo);
    }

    @Transactional(readOnly = true)
    public boolean existeUsuarioPorUsernameOCorreo(String username, String correo) {
        return usuarioRepository.existsByUsernameOrCorreo(username, correo);
    }

    @Transactional(readOnly = true)
    public boolean existeCedula(String cedula) {
        return usuarioRepository.existsByCedula(cedula);
    }

    @Transactional(readOnly = true)
    public boolean existeUsername(String username, String cedulaActual) {
        if (cedulaActual == null || cedulaActual.isBlank()) {
            return usuarioRepository.existsByUsername(username);
        }
        return usuarioRepository.existsByUsernameAndCedulaNot(username, cedulaActual);
    }

    @Transactional(readOnly = true)
    public boolean existeCorreo(String correo, String cedulaActual) {
        if (cedulaActual == null || cedulaActual.isBlank()) {
            return usuarioRepository.existsByCorreo(correo);
        }
        return usuarioRepository.existsByCorreoAndCedulaNot(correo, cedulaActual);
    }

    @Transactional
    public Usuario save(Usuario usuario) {
        return save(usuario, true);
    }

    @Transactional
    public Usuario save(Usuario usuario, boolean encriptaClave) {
        Optional<Usuario> existenteOpt = usuarioRepository.findById(usuario.getCedula());
        boolean asignarRol = false;

        if (existenteOpt.isEmpty()) {
            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                throw new IllegalArgumentException("La contraseña es obligatoria para nuevos usuarios.");
            }
            // La primera vez como activación pendiente no se encripta; al activar o crear normal sí
            usuario.setPassword(encriptaClave ? passwordEncoder.encode(usuario.getPassword()) : usuario.getPassword());
        } else {
            Usuario usuarioExistente = existenteOpt.get();
            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                // El campo de password viene vacío: se conserva el hash existente en BD
                usuario.setPassword(usuarioExistente.getPassword());
            } else {
                usuario.setPassword(encriptaClave ? passwordEncoder.encode(usuario.getPassword()) : usuario.getPassword());
            }
            if (usuario.getRutaImagenPerfil() == null || usuario.getRutaImagenPerfil().isBlank()) {
                usuario.setRutaImagenPerfil(usuarioExistente.getRutaImagenPerfil());
            }
            if (usuario.getEspecialidad() == null) {
                usuario.setEspecialidad(usuarioExistente.getEspecialidad());
            }
            if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
                usuario.setRoles(usuarioExistente.getRoles());
            }
        }

        if (usuario.isActivo() && (usuario.getRoles() == null || usuario.getRoles().isEmpty())) {
            asignarRol = true;
        }

        usuario = usuarioRepository.save(usuario);

        if (asignarRol) {
            // Cuando se activa un auto-registro nuevo se asigna el rol CLIENTE por defecto
            asignarRolPorUsername(usuario.getUsername(), "CLIENTE");
        }

        return usuario;
    }

    @Transactional
    public Usuario asignarRolPorUsername(String username, String rolStr) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + username));
        Rol rol = rolRepository.findByRol(rolStr)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + rolStr));
        if (usuario.getRoles() == null) {
            usuario.setRoles(new ArrayList<>());
        }
        if (usuario.getRoles().stream().noneMatch(r -> r.getIdRol().equals(rol.getIdRol()))) {
            usuario.getRoles().add(rol);
        }
        return usuarioRepository.save(usuario);
    }

    // Sección para gestionar roles a usuarios (estilo TechShop)

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioConRolesPorUsername(String username) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
        usuarioOpt.ifPresent(u -> {
            if (u.getRoles() != null) {
                u.getRoles().size();
            }
        });
        return usuarioOpt;
    }

    @Transactional(readOnly = true)
    public List<String> getRolesNombres() {
        return rolRepository.findAll().stream()
                .map(Rol::getRol)
                .toList();
    }

    @Transactional
    public Usuario eliminarRol(String username, Integer idRol) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + username));
        if (usuario.getRoles() != null) {
            usuario.getRoles().removeIf(rol -> rol.getIdRol().equals(idRol));
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void delete(String cedula) {
        if (!usuarioRepository.existsById(cedula)) {
            throw new IllegalArgumentException("El usuario con cédula " + cedula + " no existe.");
        }
        try {
            usuarioRepository.deleteById(cedula);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            log.warn("No fue posible eliminar el usuario con cédula {} por registros asociados", cedula, e);
            throw e;
        }
    }

    @Transactional
    public void cambiarEstado(String cedula) {
        usuarioRepository.findById(cedula).ifPresent(u -> {
            u.setActivo(!u.isActivo());
            usuarioRepository.save(u);
        });
    }

    public boolean tieneAlgunRol(Authentication auth, String... roles) {
        if (auth == null) {
            return false;
        }
        for (String rol : roles) {
            String authority = "ROLE_" + rol;
            if (auth.getAuthorities().stream().anyMatch(a -> authority.equals(a.getAuthority()))) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public String getCedulaPorAuthentication(Authentication auth) {
        if (auth == null) {
            return null;
        }
        return usuarioRepository.findByUsername(auth.getName())
                .map(Usuario::getCedula)
                .orElse(null);
    }
}

