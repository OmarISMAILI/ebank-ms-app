package net.ismaili.ebankservice.services;

import net.ismaili.ebankservice.entities.BankAccount;
import net.ismaili.ebankservice.feign.CustomerRestClient;
import net.ismaili.ebankservice.model.Customer;
import net.ismaili.ebankservice.repository.BankAccountRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.sql.DatabaseMetaData;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class EbankService {
    private BankAccountRepository accountRepository;
    private CustomerRestClient customerRestClient;

    public EbankService(BankAccountRepository accountRepository, CustomerRestClient customerRestClient) {
        this.accountRepository = accountRepository;
        this.customerRestClient = customerRestClient;
    }
@McpTool(description = "Get all bank accounts")
    public List<BankAccount> getAllBankAccounts(){
        return  accountRepository.findAll();
    }
    @McpTool(description = "Get bank account by ID")

    public BankAccount getBankAccountById(@McpToolParam(description = "the bank account ID") String id){
        BankAccount bankAccount = accountRepository.findById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        bankAccount.setCustomer(customerRestClient.getCustomerById(bankAccount.getCustomerId()));
        return bankAccount;

    }
    @McpTool(description = "Save a new bank account ")
    public BankAccount saveBankAccount (@McpToolParam(description = "The bank account to save(balance, type, customerID") BankAccount bankAccount){
        try {
            Customer customer = customerRestClient.getCustomerById(bankAccount.getCustomerId());
            bankAccount.setId(UUID.randomUUID().toString());
            bankAccount.setCreatedAt(new Date());
            return accountRepository.save(bankAccount);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }

    }
}
