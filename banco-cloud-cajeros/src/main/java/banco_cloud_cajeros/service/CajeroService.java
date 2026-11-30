package banco_cloud_cajeros.service;

import banco_cloud_cajeros.entity.Cajero;
import banco_cloud_cajeros.kafka.event.CajeroKafkaEvent;
import banco_cloud_cajeros.kafka.producer.CajeroKafkaProducer;
import banco_cloud_cajeros.rabbit.producer.CajeroEventProducer;
import banco_cloud_cajeros.repository.CajeroRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class CajeroService {

    private final CajeroRepository repository;

    private final CajeroEventProducer eventProducer;
    private final CajeroKafkaProducer cajeroKafkaProducer;


    public CajeroService(
            CajeroRepository repository,
            CajeroEventProducer eventProducer,
            CajeroKafkaProducer cajeroKafkaProducer
    ) {

        this.repository = repository;
        this.eventProducer = eventProducer;
        this.cajeroKafkaProducer = cajeroKafkaProducer;
    }


    public List<Cajero> obtenerTodos() {

        return repository.findByActivoTrue();
    }


    public List<Cajero> buscarPorComuna(
            String comuna
    ) {

        return repository
                .findByComunaIgnoreCaseAndActivoTrue(
                        comuna
                );
    }


    public List<Cajero> buscarPorRegion(
            String region
    ) {

        return repository
                .findByRegionIgnoreCaseAndActivoTrue(
                        region
                );
    }


    public List<Cajero> buscarPorSucursal(
            Long sucursalId
    ) {

        return repository
                .findBySucursalIdAndActivoTrue(
                        sucursalId
                );
    }


    public Cajero obtenerPorId(
            Long id
    ) {

        return repository
                .findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Cajero no encontrado"
                        )
                );
    }


    public Cajero crear(
            Cajero cajero
    ) {

        cajero.setActivo(true);


        Cajero guardado =
                repository.save(cajero);


        /*
         * Después de guardar correctamente
         * publicamos el evento.
         */

        eventProducer
                .publicarCajeroCreado(
                        guardado
                );

        cajeroKafkaProducer.enviarEvento(new CajeroKafkaEvent(
                guardado.getId(),
                guardado.getDireccion() + ", " + guardado.getComuna() + ", " + guardado.getRegion(),
                guardado.isActivo() ? "ACTIVO" : "INACTIVO",
                "CAJERO_CREADO",
                Instant.now()
        ));


        return guardado;
    }


    public Cajero actualizar(
            Long id,
            Cajero datos
    ) {

        Cajero cajero =
                obtenerPorId(id);


        cajero.setNombre(
                datos.getNombre()
        );

        cajero.setDireccion(
                datos.getDireccion()
        );

        cajero.setComuna(
                datos.getComuna()
        );

        cajero.setRegion(
                datos.getRegion()
        );

        cajero.setHorarioApertura(
                datos.getHorarioApertura()
        );

        cajero.setHorarioCierre(
                datos.getHorarioCierre()
        );

        cajero.setSucursalId(
                datos.getSucursalId()
        );


        Cajero cajeroGuardado = repository.save(cajero);
        cajeroKafkaProducer.enviarEvento(new CajeroKafkaEvent(
                cajeroGuardado.getId(),
                cajeroGuardado.getDireccion() + ", " + cajeroGuardado.getComuna() + ", " + cajeroGuardado.getRegion(),
                cajeroGuardado.isActivo() ? "ACTIVO" : "INACTIVO",
                "CAJERO_ACTUALIZADO",
                Instant.now()
        ));

        return cajeroGuardado;
    }


    public void desactivar(
            Long id
    ) {

        Cajero cajero =
                obtenerPorId(id);


        cajero.setActivo(false);


        repository.save(
                cajero
        );
    }
}