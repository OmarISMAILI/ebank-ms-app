package net.ismaili.customerservice.service;

import net.ismaili.customerservice.entities.Customer;
import net.ismaili.customerservice.repository.CustomerRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    private CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
@McpTool(description = "Get all customers")
    public List<Customer> getAllCustomers(){
        return customerRepository.findAll();
    }
    @McpTool(description = "find customer by id")

    public Customer findCustomerById(Long id){
        return customerRepository.findById(id).orElseThrow(()->new RuntimeException("Customer not found")) ;
    }
    @McpTool(description = "Save a new customer without specifying an ID")

    public Customer saveCustomer(@McpToolParam(description = "Customer with name and email only") Customer customer){
        customer.setId(null);
        return customerRepository.save(customer);
    }
}
