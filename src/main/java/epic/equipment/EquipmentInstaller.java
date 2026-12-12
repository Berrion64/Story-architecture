package epic.equipment;

import epic.equipment.api.EquipmentResource;
import epic.equipment.api.EquipmentResponseMapper;
import epic.equipment.api.EquipmentNotFoundExceptionMapper;
import epic.equipment.application.EquipmentOutputMapper;
import epic.equipment.application.GetEquipmentCatalogUseCase;
import epic.equipment.application.GetEquipmentByIdUseCase;
import epic.equipment.domain.EquipmentRepository;
import epic.equipment.infrastructure.InMemoryEquipmentRepository;

import org.glassfish.jersey.server.ResourceConfig;

public class EquipmentInstaller {

    public void install(ResourceConfig resourceConfig) {
        EquipmentRepository repository =
                new InMemoryEquipmentRepository();

        EquipmentOutputMapper outputMapper =
                new EquipmentOutputMapper();

        GetEquipmentCatalogUseCase getEquipmentCatalogUseCase =
                new GetEquipmentCatalogUseCase(repository, outputMapper);

        GetEquipmentByIdUseCase getEquipmentByIdUseCase =
                new GetEquipmentByIdUseCase(repository, outputMapper);

        EquipmentResponseMapper responseMapper =
                new EquipmentResponseMapper();

        resourceConfig.register(
                new EquipmentResource(
                        getEquipmentCatalogUseCase,
                        getEquipmentByIdUseCase,
                        responseMapper
                )
        );

        resourceConfig.register(
                EquipmentNotFoundExceptionMapper.class
        );
    }
}