package ma.enset.ebank.commands.dto;

public record CreditAccountRequestDTO(String accountId, double amount, String currency) {
}
