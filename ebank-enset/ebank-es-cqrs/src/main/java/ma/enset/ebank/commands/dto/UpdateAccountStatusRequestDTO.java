package ma.enset.ebank.commands.dto;

import ma.enset.ebank.enums.AccountStatus;

public record UpdateAccountStatusRequestDTO(String accountId, AccountStatus status) {
}
