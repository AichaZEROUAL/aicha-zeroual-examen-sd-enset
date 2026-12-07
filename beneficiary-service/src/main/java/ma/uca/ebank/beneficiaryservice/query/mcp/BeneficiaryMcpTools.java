package ma.uca.ebank.beneficiaryservice.query.mcp;

import ma.uca.ebank.beneficiaryservice.query.queries.BeneficiaryListResponse;
import ma.uca.ebank.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.uca.ebank.commonapi.BeneficiaryResponse;
import ma.uca.ebank.commonapi.GetBeneficiaryByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP en lecture seule : ils passent par le Query Bus, comme l'API REST. */
@Component
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaryMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @McpTool(name = "getAllBeneficiaries", description = "Liste tous les beneficiaires avec leur identifiant, nom, prenom, RIB et type de personne")
    public List<BeneficiaryResponse> getAllBeneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                        ResponseTypes.instanceOf(BeneficiaryListResponse.class))
                .join()
                .beneficiaries();
    }

    @McpTool(name = "getBeneficiaryById", description = "Retourne un beneficiaire a partir de son identifiant")
    public BeneficiaryResponse getBeneficiaryById(
            @McpToolParam(description = "Identifiant du beneficiaire") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                        ResponseTypes.instanceOf(BeneficiaryResponse.class))
                .join();
    }
}
