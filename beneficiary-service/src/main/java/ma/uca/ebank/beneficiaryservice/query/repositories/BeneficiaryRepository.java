package ma.uca.ebank.beneficiaryservice.query.repositories;

import ma.uca.ebank.beneficiaryservice.query.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
}
