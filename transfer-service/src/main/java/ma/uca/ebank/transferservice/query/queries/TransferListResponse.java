package ma.uca.ebank.transferservice.query.queries;

import java.util.List;

public record TransferListResponse(List<TransferResponse> transfers) {
}
