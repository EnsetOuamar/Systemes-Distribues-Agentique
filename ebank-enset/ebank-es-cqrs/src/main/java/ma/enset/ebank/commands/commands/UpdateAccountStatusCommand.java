package ma.enset.ebank.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.ebank.enums.AccountStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor
public class UpdateAccountStatusCommand {
    @TargetAggregateIdentifier
    private final String accountId;
    private final AccountStatus status;
}
