package com.TrackFit.service;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.TrackFit.domain.Usuario;
import com.TrackFit.repository.UsuarioRepository;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Service("userDetailsService")
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    //Se accede al repositorio de usuarios
    private final UsuarioRepository usuarioRepository;
    
    //Se va a almacenar la foto del usuario en una variable de session
    private final HttpSession session;

    //Este metodo busca un usuario en la tabla de usuarios, por el username
    //Si lo encuentra se guarda la foto en una varianble de session

    @Override
    @Transactional(readOnly=true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        //Se busca el usuario por medio del username o correo si está activo
        Usuario usuario = usuarioRepository.findByUsernameAndActivoTrue(username)
                .or(() -> usuarioRepository.findByCorreo(username).filter(Usuario::isActivo))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado " + username));

        //Si estamos aca.. es que el usuario si se encontro... pondemos tomar su foto
        session.removeAttribute("imagenUsuario");
        session.setAttribute("imagenUsuario", usuario.getRutaImagenPerfil());
        session.setAttribute("nombreUsuario", usuario.getNombreCompleto());

        //Se cargan los roles del usuario y se generan como roles de seguridad...
        var roles = (usuario.getRoles() != null ? usuario.getRoles().stream() : java.util.stream.Stream.<com.TrackFit.domain.Rol>empty())
                .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getRol()))
                .collect(Collectors.toSet());

        //Se retorna el usuario con la informacion necesaria
        return new User(usuario.getUsername(),usuario.getPassword(),roles);
    }
}
