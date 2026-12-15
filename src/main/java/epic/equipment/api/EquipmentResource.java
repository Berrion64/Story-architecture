package epic.equipment.api;

import epic.equipment.application.GetEquipmentCatalogUseCase;
import epic.equipment.application.GetEquipmentByIdUseCase;

import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/equipment")
@Produces(MediaType.APPLICATION_JSON)
public class EquipmentResource {

    private final GetEquipmentCatalogUseCase getEquipmentCatalogUseCase;
    private final GetEquipmentByIdUseCase getEquipmentByIdUseCase;
    private final EquipmentResponseMapper mapper;

    @Inject
    public EquipmentResource(
            GetEquipmentCatalogUseCase getEquipmentCatalogUseCase,
            GetEquipmentByIdUseCase getEquipmentByIdUseCase,
            EquipmentResponseMapper mapper
    ) {
        this.getEquipmentCatalogUseCase = getEquipmentCatalogUseCase;
        this.getEquipmentByIdUseCase = getEquipmentByIdUseCase;
        this.mapper = mapper;
    }

    @GET
    public Response getEquipmentCatalog() {
        JsonArrayBuilder catalog = Json.createArrayBuilder();

        getEquipmentCatalogUseCase.execute()
                .stream()
                .map(mapper::toResponse)
                .forEach(catalog::add);

        return Response.ok(catalog.build().toString()).build();
    }

    @GET
    @Path("/{equipmentId}")
    public Response getEquipmentById(
            @PathParam("equipmentId") String equipmentId
    ) {
        JsonObject equipment = mapper.toResponse(
                getEquipmentByIdUseCase.execute(equipmentId)
        );

        return Response.ok(equipment.toString()).build();
    }
}
