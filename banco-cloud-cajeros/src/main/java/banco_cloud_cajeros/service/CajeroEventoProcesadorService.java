package banco_cloud_cajeros.service;

import banco_cloud_cajeros.kafka.event.CajeroKafkaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CajeroEventoProcesadorService {

    private static final Logger log = LoggerFactory.getLogger(CajeroEventoProcesadorService.class);

    public void procesarEventoCajero(CajeroKafkaEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Payload nulo en evento de cajero");
        }
        if (event.cajeroId() == null || event.cajeroId() <= 0) {
            throw new IllegalArgumentException("cajeroId inválido: " + event.cajeroId());
        }
        if (event.ubicacion() == null || event.ubicacion().isBlank()) {
            throw new IllegalArgumentException("La ubicación del cajero es obligatoria");
        }
        if (event.estado() == null || event.estado().isBlank()) {
            throw new IllegalArgumentException("El estado del cajero es obligatorio");
        }

        log.info("[DOMINIO-CAJEROS] Evento {} procesado -> cajeroId={}, ubicacion={}, estado={}",
                event.tipoEvento(), event.cajeroId(), event.ubicacion(), event.estado());
    }
}