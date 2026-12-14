package ma.enset.ebank.query.handlers;

import ma.enset.ebank.query.dto.AccountStatementDTO;
import ma.enset.ebank.query.entities.Account;
import ma.enset.ebank.query.queries.GetAccountStatementQuery;
import ma.enset.ebank.query.queries.GetAllAccountsQuery;
import ma.enset.ebank.query.repositories.AccountOperationRepository;
import ma.enset.ebank.query.repositories.AccountRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AccountQueryHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository accountOperationRepository;

    public AccountQueryHandler(AccountRepository accountRepository,
                               AccountOperationRepository accountOperationRepository) {
        this.accountRepository = accountRepository;
        this.accountOperationRepository = accountOperationRepository;
    }

    @QueryHandler
    public List<Account> on(GetAllAccountsQuery query) {
        return accountRepository.findAll();
    }

    @QueryHandler
    public AccountStatementDTO on(GetAccountStatementQuery query) {
        Account account = accountRepository.findById(query.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found: " + query.getAccountId()));
        return new AccountStatementDTO(
                account.getId(),
                account.getBalance(),
                account.getCurrency(),
                account.getStatus(),
                accountOperationRepository.findByAccountIdOrderByDateAsc(account.getId()));
    }
}
