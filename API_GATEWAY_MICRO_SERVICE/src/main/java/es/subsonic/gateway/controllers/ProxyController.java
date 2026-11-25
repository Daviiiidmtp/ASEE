package es.subsonic.gateway.controllers;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.subsonic.gateway.proxy.ProxyService;
import jakarta.servlet.http.HttpServletRequest;

/** Recibe cualquier petición a /api/** (todos los métodos) y la delega en el proxy. */
@RestController
public class ProxyController {

    private final ProxyService proxy;

    public ProxyController(ProxyService proxy) {
        this.proxy = proxy;
    }

    @RequestMapping("/api/**")
    public ResponseEntity<byte[]> reenviar(HttpServletRequest peticion) throws IOException {
        return proxy.reenviar(peticion);
    }
}
