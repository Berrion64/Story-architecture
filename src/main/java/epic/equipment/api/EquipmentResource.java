package epic.equipment.api;

import epic.equipment.application.GetEquipmentCatalogUseCase;

import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/equipment")
@Produces(MediaType.APPLICATION_JSON)
public class EquipmentResource {

    private final GetEquipmentCatalogUseCase useCase;
    private final EquipmentResponseMapper mapper;

    @Inject
    public EquipmentResource(
            GetEquipmentCatalogUseCase useCase,
            EquipmentResponseMapper mapper
    ) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @GET
    public Response getEquipmentCatalog() {
        JsonArrayBuilder catalog = Json.createArrayBuilder();

        useCase.execute().stream()
                .map(mapper::toResponse)
                .forEach(catalog::add);

        return Response.ok(catalog.build().toString()).build();
    }
}
