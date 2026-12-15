package epic.equipment.api;

import epic.equipment.domain.EquipmentNotFoundException;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class EquipmentNotFoundExceptionMapper
        implements ExceptionMapper<EquipmentNotFoundException> {

    @Override
    public Response toResponse(EquipmentNotFoundException exception) {
        JsonObject error = Json.createObjectBuilder()
                .add("error", "EQUIPMENT_NOT_FOUND")
                .add("description", exception.getMessage())
                .build();

        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(error.toString())
                .build();
    }
}
