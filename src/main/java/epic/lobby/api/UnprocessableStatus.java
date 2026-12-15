package epic.lobby.api;

import jakarta.ws.rs.core.Response;

enum UnprocessableStatus implements Response.StatusType {
    UNPROCESSABLE_CONTENT;

    @Override public int getStatusCode() { return 422; }

    @Override public Response.Status.Family getFamily() { return Response.Status.Family.CLIENT_ERROR; }

    @Override public String getReasonPhrase() { return "Unprocessable Content"; }
}
