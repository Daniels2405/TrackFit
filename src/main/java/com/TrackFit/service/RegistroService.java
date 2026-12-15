package com.TrackFit.service;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Optional;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;

import com.TrackFit.domain.Constante;
import com.TrackFit.domain.Usuario;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegistroService {

    private static final String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CorreoService correoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;
    private final ConstanteService constanteService;

    // Este método se usa en el enlace del correo enviado para activar la cuenta o restablecer clave
    public Model activar(Model model, String username, String clave) {
        Optional<Usuario> usuario = usuarioService.getUsuarioPorUsernameYPassword(username, clave);
        if (usuario.isPresent()) {
            model.addAttribute("usuario", usuario.get());
        } else {
            Locale locale = LocaleContextHolder.getLocale();
            model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, locale));
            model.addAttribute("mensaje", messageSource.getMessage("registro.activar.error", null, locale));
        }
        return model;
    }

    // Este método es el que finalmente activa el usuario en el sistema y encripta su contraseña
    public void activar(Usuario usuario) {
        usuario.setActivo(true);
        usuarioService.save(usuario, true);
    }

    @Transactional(rollbackFor = Exception.class)
    public Model crearUsuario(Model model, Usuario usuario) throws MessagingException {
        Locale locale = LocaleContextHolder.getLocale();
        String mensaje;
        if (!usuarioService.existeCedula(usuario.getCedula())
                && !usuarioService.existeUsuarioPorUsernameOCorreo(usuario.getUsername(), usuario.getCorreo())) {
            String clave = demeClave();
            usuario.setPassword(clave);
            usuario.setActivo(false);
            usuarioService.save(usuario, false);
            enviaCorreoActivar(usuario, clave);
            mensaje = String.format(
                    messageSource.getMessage("registro.mensaje.activacion", null, locale),
                    usuario.getCorreo());
        } else {
            mensaje = String.format(
                    messageSource.getMessage("registro.mensaje.usuario.o.correo", null, locale),
                    usuario.getUsername(), usuario.getCorreo());
        }
        model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, locale));
        model.addAttribute("mensaje", mensaje);
        return model;
    }

    @Transactional(rollbackFor = Exception.class)
    public Model recordarUsuario(Model model, Usuario usuario) throws MessagingException {
        Locale locale = LocaleContextHolder.getLocale();
        String mensaje;
        Optional<Usuario> usuarioOpt;
        try {
            usuarioOpt = usuarioService.getUsuarioPorUsernameOCorreo(
                    usuario.getUsername(), usuario.getCorreo());
        } catch (IncorrectResultSizeDataAccessException e) {
            usuarioOpt = Optional.empty();
        }
        if (usuarioOpt.isPresent()) {
            Usuario usuarioEncontrado = usuarioOpt.get();
            String clave = demeClave();
            usuarioEncontrado.setPassword(clave);
            usuarioEncontrado.setActivo(false);
            usuarioService.save(usuarioEncontrado, false);
            enviaCorreoRecordar(usuarioEncontrado, clave);
            mensaje = String.format(
                    messageSource.getMessage("registro.mensaje.recordar.ok", null, locale),
                    usuarioEncontrado.getCorreo());
        } else {
            mensaje = String.format(
                    messageSource.getMessage("registro.mensaje.usuario.o.correo", null, locale),
                    usuario.getUsername(), usuario.getCorreo());
        }
        model.addAttribute("titulo", messageSource.getMessage("registro.recordar", null, locale));
        model.addAttribute("mensaje", mensaje);
        return model;
    }

    private String demeClave() {
        StringBuilder clave = new StringBuilder(40);
        for (int i = 0; i < 40; i++) {
            clave.append(CARACTERES.charAt(RANDOM.nextInt(CARACTERES.length())));
        }
        return clave.toString();
    }

    private void enviaCorreoActivar(Usuario usuario, String clave) throws MessagingException {
        Locale locale = LocaleContextHolder.getLocale();
        String mensaje = messageSource.getMessage("registro.correo.activar", null, locale);
        var servidor = getServidor();
        mensaje = String.format(mensaje, usuario.getNombre(), usuario.getApellido1(), servidor, usuario.getUsername(), clave);
        String asunto = messageSource.getMessage("registro.activar.url", null, locale);
        correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, mensaje);
    }

    private void enviaCorreoRecordar(Usuario usuario, String clave) throws MessagingException {
        Locale locale = LocaleContextHolder.getLocale();
        String mensaje = messageSource.getMessage("registro.correo.recordar", null, locale);
        var servidor = getServidor();
        mensaje = String.format(mensaje, usuario.getNombre(), usuario.getApellido1(), servidor, usuario.getUsername(), clave);
        String asunto = messageSource.getMessage("registro.recordar.url", null, locale);
        correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, mensaje);
    }

    private String getServidor() {
        Optional<Constante> constante = constanteService.findByAtributo("servidor.http");
        String valor = constante.map(Constante::getValor).orElse("http://localhost");
        if (!valor.startsWith("http://") && !valor.startsWith("https://")) {
            return "http://" + valor;
        }
        return valor;
    }
}
