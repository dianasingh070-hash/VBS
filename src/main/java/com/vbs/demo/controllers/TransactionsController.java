package com.vbs.demo.controllers;


import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins ="*")//it is used because ports of frontend and backend cannot communicate
public class TransactionsController {
    @Autowired//it is used because interface is used
    UserRepo userRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @PostMapping("/deposit")
    public String deposit(@RequestBody Transactions obj)
    {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User Not Found"));
        double newBalance = user.getBalance() + obj.getAmount();
        user.setBalance(newBalance);//here we update the new balance in the user table (main table)
        userRepo.save(user);

        //this is created beacause of the passbook and also for updating value
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());//here we update the old balance in transaction table
        t.setCurrBalance(newBalance);//new updated value
        t.setDescription("Rs "+obj.getAmount()+" Deposited Successfully");
        t.setUserId(obj.getId());//the user id of the user is given to the transaction table
        transactionRepo.save(t);
        return "Deposited Successful";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody Transactions obj)
    {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User Not Found"));
        double newBalance = user.getBalance() - obj.getAmount();
        if(newBalance < 0)
        {
            return "Insufficient Balance";
        }
        user.setBalance(newBalance);//here we update the new balance in the user table (main table)
        userRepo.save(user);

        //this is created beacause of the passbook and also for updating value
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());//here we update the old balance in transaction table
        t.setCurrBalance(newBalance);//new updated value
        t.setDescription("Rs "+obj.getAmount()+" Withdrawal Successfully");
        t.setUserId(obj.getId());//the user id of the user is given to the transaction table
        transactionRepo.save(t);
        return "Withdrawal Successful";
    }
    @PostMapping ("/transfer")
    public String deposit(@RequestBody TransferDto obj)//here the transferdto is created because the user gives the temporary information in the transfer section
    {
        User sender = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User Not Found"));//stores the senders details in the user class
        User rec = userRepo.findByUsername(obj.getUsername());//stores receivers info

        if(rec == null) return "Receiver Not Found";//checks the receiver is there or not
        if(obj.getAmount() < 1) return "Invalid Amount";//the entered amount should be greater than 0
        if(rec.getId() == sender.getId()) return "Self Transfer is not Allowed";
        double sbalance = sender.getBalance() - obj.getAmount();//updates the balance
        if(sbalance < 0) return "Insufficient Balance";//checks the updated value is in negative or not
        sender.setBalance(sbalance);//set the balance to the senders info
        rec.setBalance(rec.getBalance() + obj.getAmount());//set the balance to the receivers info

        userRepo.save(sender);//saves the info in user database
        userRepo.save(rec);//saves the info in the user db

        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();

        t1.setAmount(obj.getAmount());//set the amount which is deducted or received in the transaction table
        t1.setCurrBalance(sbalance);//set the updated balance
        t1.setDescription("Rs "+obj.getAmount()+" is sent to "+obj.getUsername());
        t1.setUserId(sender.getId());//set the user id where does the amount is transfered

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rec.getBalance());
        t2.setDescription("Rs +"+obj.getAmount()+" is Received from "+sender.getUsername());
        t2.setUserId(rec.getId());

        transactionRepo.save(t1);//updates the table in the transaction db
        transactionRepo.save(t2);//updates the table in same table
        return "Transfer Completed Successfully";
    }
    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }
}
