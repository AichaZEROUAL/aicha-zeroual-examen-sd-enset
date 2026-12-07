package ma.uca.ebank.transferservice.query.mcp;

import ma.uca.ebank.transferservice.query.queries.GetAllTransfersQuery;
import ma.uca.ebank.transferservice.query.queries.GetTransferByIdQuery;
import ma.uca.ebank.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.uca.ebank.transferservice.query.queries.TransferListResponse;
import ma.uca.ebank.transferservice.query.queries.TransferResponse;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP en lecture seule : ils passent par le Query Bus, comme l'API REST. */
@Component
public class TransferMcpTools {

    private final QueryGateway queryGateway;

    public TransferMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @McpTool(name = "getAllTransfers", description = "Liste tous les virements avec leur montant en DH, date, type et etat (PENDING, EXECUTED, REJECTED, CANCELED)")
    public List<TransferResponse> getAllTransfers() {
        return queryGateway.query(new GetAllTransfersQuery(),
                        ResponseTypes.instanceOf(TransferListResponse.class))
                .join()
                .transfers();
    }

    @McpTool(name = "getTransferById", description = "Retourne un virement a partir de son identifiant")
    public TransferResponse getTransferById(@McpToolParam(description = "Identifiant du virement") String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(TransferResponse.class))
                .join();
    }

    @McpTool(name = "getTransfersByBeneficiary", description = "Liste les virements d'un beneficiaire a partir de l'identifiant du beneficiaire")
    public List<TransferResponse> getTransfersByBeneficiary(
            @McpToolParam(description = "Identifiant du beneficiaire") String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                        ResponseTypes.instanceOf(TransferListResponse.class))
                .join()
                .transfers();
    }
}
