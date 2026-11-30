package banco_cloud_usuarios.service;

import banco_cloud_usuarios.kafka.event.UsuarioKafkaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UsuarioEventoProcesadorService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioEventoProcesadorService.class);

    public void procesarEventoUsuario(UsuarioKafkaEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Payload nulo en evento de usuario");
        }
        if (event.usuarioId() == null || event.usuarioId() <= 0) {
            throw new IllegalArgumentException("usuarioId inválido: " + event.usuarioId());
        }
        if (event.email() == null || !event.email().contains("@")) {
            throw new IllegalArgumentException("Email inválido en evento de usuario: " + event.email());
        }
        if (event.tipoEvento() == null || event.tipoEvento().isBlank()) {
            throw new IllegalArgumentException("tipoEvento es obligatorio");
        }

        // Lógica de dominio (auditoría / analítica / notificación)
        log.info("[DOMINIO-USUARIOS] Procesado evento {} para usuarioId={} ({}) en {}",
                event.tipoEvento(), event.usuarioId(), event.email(), event.timestamp());
    }

    public void registrarAuditoria(UsuarioKafkaEvent event) {
        log.info("[AUDITORIA-USUARIOS] Registro analítico -> tipo={}, usuarioId={}, email={}",
                event.tipoEvento(), event.usuarioId(), event.email());
    }
}