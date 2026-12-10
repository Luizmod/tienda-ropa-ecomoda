package com.tienda.controller;

import com.tienda.service.NotificacionService;
import com.tienda.service.UsuarioAutenticado;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/notificacion")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;
    private final MessageSource mensajes;

    @GetMapping("/listado")
    public String listado(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        Long idUsuario = usuario.getIdUsuario();
        model.addAttribute("pestanaActiva", "notificaciones");
        model.addAttribute("notificaciones", notificacionService.listarPorUsuario(idUsuario));
        model.addAttribute("preferencias", notificacionService.obtenerPreferencias(idUsuario));
        return "notificacion/listado";
    }

    @PostMapping("/leer/{idNotificacion}")
    public String marcarLeida(@AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long idNotificacion) {
        notificacionService.marcarComoLeida(idNotificacion, usuario.getIdUsuario());
        return "redirect:/notificacion/listado";
    }

    @PostMapping("/preferencias")
    public String guardarPreferencias(@AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam(defaultValue = "false") boolean pedidos,
            @RequestParam(defaultValue = "false") boolean promociones,
            @RequestParam(defaultValue = "false") boolean novedades,
            RedirectAttributes atributos, Locale idioma) {
        notificacionService.guardarPreferencias(usuario.getIdUsuario(), pedidos, promociones, novedades);
        atributos.addFlashAttribute("todoOk", mensajes.getMessage("notificacion.actualizadas", null, idioma));
        return "redirect:/notificacion/listado";
    }

    @PostMapping("/restablecer")
    public String restablecerPreferencias(@AuthenticationPrincipal UsuarioAutenticado usuario,
            RedirectAttributes atributos, Locale idioma) {
        notificacionService.restablecerPreferencias(usuario.getIdUsuario());
        atributos.addFlashAttribute("todoOk", mensajes.getMessage("notificacion.restablecidas", null, idioma));
        return "redirect:/notificacion/listado";
    }
}
