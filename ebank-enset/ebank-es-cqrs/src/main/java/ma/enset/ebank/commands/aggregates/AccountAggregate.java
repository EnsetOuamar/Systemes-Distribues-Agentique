package ma.enset.ebank.commands.aggregates;

import lombok.extern.slf4j.Slf4j;
import ma.enset.ebank.commands.commands.AddAccountCommand;
import ma.enset.ebank.commands.commands.CreditAccountCommand;
import ma.enset.ebank.commands.commands.DebitAccountCommand;
import ma.enset.ebank.commands.commands.UpdateAccountStatusCommand;
import ma.enset.ebank.enums.AccountStatus;
import ma.enset.ebank.events.AccountActivatedEvent;
import ma.enset.ebank.events.AccountCreatedEvent;
import ma.enset.ebank.events.AccountCreditedEvent;
import ma.enset.ebank.events.AccountDebitedEvent;
import ma.enset.ebank.events.AccountStatusUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@Slf4j
public class AccountAggregate {

    @AggregateIdentifier
    private String accountId;
    private double balance;
    private String currency;
    private AccountStatus status;

    public AccountAggregate() {
    }

    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        log.info("AddAccountCommand received");
        if (command.getInitialBalance() < 0)
            throw new IllegalArgumentException("Initial balance must be positive");
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getAccountId(),
                command.getInitialBalance(),
                command.getCurrency(),
                AccountStatus.CREATED));

        AggregateLifecycle.apply(new AccountActivatedEvent(
                command.getAccountId(),
                AccountStatus.ACTIVATED));
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
        log.info("CreditAccountCommand received");
        if (!AccountStatus.ACTIVATED.equals(status))
            throw new IllegalStateException("Account " + accountId + " is not activated");
        if (command.getAmount() <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        AggregateLifecycle.apply(new AccountCreditedEvent(
                command.getAccountId(),
                command.getAmount(),
                command.getCurrency()));
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        log.info("DebitAccountCommand received");
        if (!AccountStatus.ACTIVATED.equals(status))
            throw new IllegalStateException("Account " + accountId + " is not activated");
        if (command.getAmount() <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        if (balance < command.getAmount())
            throw new IllegalStateException("Insufficient balance: " + balance + " < " + command.getAmount());
        AggregateLifecycle.apply(new AccountDebitedEvent(
                command.getAccountId(),
                command.getAmount(),
                command.getCurrency()));
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) {
        log.info("UpdateAccountStatusCommand received");
        if (status.equals(command.getStatus()))
            throw new IllegalStateException("Account is already in status " + command.getStatus());
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(
                command.getAccountId(),
                command.getStatus()));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.getAccountId();
        this.balance = event.getInitialBalance();
        this.currency = event.getCurrency();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        this.balance += event.getAmount();
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        this.balance -= event.getAmount();
    }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) {
        this.status = event.getStatus();
    }
}
