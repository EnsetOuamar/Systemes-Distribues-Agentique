package ma.enset.ebank.query.repositories;

import ma.enset.ebank.query.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
