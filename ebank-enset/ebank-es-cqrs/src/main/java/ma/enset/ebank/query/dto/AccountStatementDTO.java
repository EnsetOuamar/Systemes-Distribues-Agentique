package ma.enset.ebank.query.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.ebank.enums.AccountStatus;
import ma.enset.ebank.query.entities.AccountOperation;

import java.util.List;

@Getter @NoArgsConstructor @AllArgsConstructor
public class AccountStatementDTO {
    private String accountId;
    private double balance;
    private String currency;
    private AccountStatus status;
    private List<AccountOperation> operations;
}
