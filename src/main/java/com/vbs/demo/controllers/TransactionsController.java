package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@CrossOrigin(origins = "*")

public class TransactionsController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionsRepo transactionsRepo;

    @PostMapping("/deposit")
    public String deposit (@RequestBody TransactionDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()-> new RuntimeException("User not found"));
        double newBalance = user.getBalance()+ obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Deposited "+obj.getAmount() + "sucessfully!");
        t.setUserId(obj.getId());
        transactionsRepo.save(t);



        return "Deposit Successful!!";
    }

    @PostMapping("/withdraw")
    public String withdraw (@RequestBody TransactionDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()-> new RuntimeException("User not found"));
        double newBalance = user.getBalance() - obj.getAmount();
        if (newBalance<0)
        {
            return "Insufficient balance";
        }
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Withdrawn "+obj.getAmount() + " sucessfully!");
        t.setUserId(obj.getId());
        transactionsRepo.save(t);



        return "Withdrawal Successful!";
    }

    @PostMapping("/transfer")
    public String deposit(@RequestBody TransferDto obj)
    {
        User sender = userRepo.findById(obj.getId()). orElseThrow(()->new RuntimeException("User not found"));
        User rec = userRepo.findByUsername(obj.getUsername());

        if(rec == null) return "Username not found";
        if(obj.getAmount()<1) return "Amount too small";

        if (rec.getId()== sender.getId()) return "Self transfer not allowed";

        double sbalance = sender.getBalance() - obj.getAmount();
        if(sbalance<0) return "Insufficient balance";

        sender.setBalance(sbalance);
        rec.setBalance(rec.getBalance()+obj.getAmount());
        userRepo.save(sender);
        userRepo.save(rec);

        Transactions ts = new Transactions();
        Transactions tr = new Transactions();

        ts.setAmount(obj.getAmount());
        ts.setCurrBalance(sbalance);
        ts.setDescription("Rs: "+ obj.getAmount()+" Sent to "+ obj.getUsername());
        ts.setUserId(sender.getId());

        tr.setAmount(obj.getAmount());
        tr.setCurrBalance(rec.getBalance());
        tr.setDescription("Rs: "+ obj.getAmount()+" Received from "+ sender.getUsername());
        tr.setUserId(rec.getId());
        transactionsRepo.save(ts);
        transactionsRepo.save(tr);

        return "Transfer completed successfully!";
    }

    @GetMapping("/passbook/{id}")
    public List <Transactions> getPaasbook(@PathVariable int id)
    {
        return transactionsRepo.findAllByUserId(id);
    }

}
