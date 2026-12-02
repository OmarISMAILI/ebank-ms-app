package net.ismaili.ebankservice.controllers;

import net.ismaili.ebankservice.entities.BankAccount;
import net.ismaili.ebankservice.service.EbankService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class EbankRestController {
    private EbankService ebankService;

    public EbankRestController(EbankService ebankService) {
        this.ebankService = ebankService;
    }
@GetMapping("/accounts")
    public List<BankAccount> getAllBankAccoounts(){
        return ebankService.getAllBankAccoounts();
    }
@GetMapping("/accounts/{id}")
    public BankAccount getBankAccountById(@PathVariable String id){
        return ebankService.getBankAccountById(id);
    }
@PostMapping("/accounts")
    public BankAccount save(BankAccount bankAccount){
        return  ebankService.save(bankAccount);
    }
}
