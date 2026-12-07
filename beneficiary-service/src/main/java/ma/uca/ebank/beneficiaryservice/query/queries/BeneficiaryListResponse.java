package ma.uca.ebank.beneficiaryservice.query.queries;

import ma.uca.ebank.commonapi.BeneficiaryResponse;

import java.util.List;

public record BeneficiaryListResponse(List<BeneficiaryResponse> beneficiaries) {
}
