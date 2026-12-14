package ma.enset.ebank.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.ebank.enums.AccountStatus;
import ma.enset.ebank.enums.OperationType;
import ma.enset.ebank.events.AccountActivatedEvent;
import ma.enset.ebank.events.AccountCreatedEvent;
import ma.enset.ebank.events.AccountCreditedEvent;
import ma.enset.ebank.events.AccountDebitedEvent;
import ma.enset.ebank.events.AccountStatusUpdatedEvent;
import ma.enset.ebank.query.entities.Account;
import ma.enset.ebank.query.entities.AccountOperation;
import ma.enset.ebank.query.queries.GetAccountStatementQuery;
import ma.enset.ebank.query.repositories.AccountOperationRepository;
import ma.enset.ebank.query.repositories.AccountRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Component
@Slf4j
@Transactional
public class AccountEventHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository accountOperationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public AccountEventHandler(AccountRepository accountRepository,
                               AccountOperationRepository accountOperationRepository,
                               QueryUpdateEmitter queryUpdateEmitter) {
        this.accountRepository = accountRepository;
        this.accountOperationRepository = accountOperationRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(AccountCreatedEvent event) {
        log.info("Projecting AccountCreatedEvent");
        accountRepository.save(Account.builder()
                .id(event.getAccountId())
                .balance(event.getInitialBalance())
                .currency(event.getCurrency())
                .status(event.getStatus())
                .createdAt(new Date())
                .build());
    }

    @EventHandler
    public void on(AccountActivatedEvent event) {
        log.info("Projecting AccountActivatedEvent");
        Account account = accountRepository.findById(event.getAccountId()).orElseThrow();
        account.setStatus(AccountStatus.ACTIVATED);
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountStatusUpdatedEvent event) {
        log.info("Projecting AccountStatusUpdatedEvent");
        Account account = accountRepository.findById(event.getAccountId()).orElseThrow();
        account.setStatus(event.getStatus());
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountCreditedEvent event) {
        log.info("Projecting AccountCreditedEvent");
        Account account = accountRepository.findById(event.getAccountId()).orElseThrow();
        AccountOperation operation = accountOperationRepository.save(AccountOperation.builder()
                .date(new Date())
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .type(OperationType.CREDIT)
                .account(account)
                .build());
        account.setBalance(account.getBalance() + event.getAmount());
        accountRepository.save(account);
        emit(account.getId(), operation);
    }

    @EventHandler
    public void on(AccountDebitedEvent event) {
        log.info("Projecting AccountDebitedEvent");
        Account account = accountRepository.findById(event.getAccountId()).orElseThrow();
        AccountOperation operation = accountOperationRepository.save(AccountOperation.builder()
                .date(new Date())
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .type(OperationType.DEBIT)
                .account(account)
                .build());
        account.setBalance(account.getBalance() - event.getAmount());
        accountRepository.save(account);
        emit(account.getId(), operation);
    }

    private void emit(String accountId, AccountOperation operation) {
        queryUpdateEmitter.emit(
                GetAccountStatementQuery.class,
                query -> accountId.equals(query.getAccountId()),
                operation);
    }
}
