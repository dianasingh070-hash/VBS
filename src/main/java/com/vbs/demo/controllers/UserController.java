package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.History.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ser.std.DelegatingSerializer;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")//for communication between different ports of the frontend and backend
public class UserController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @PostMapping("/register")//api key
    public String register(@RequestBody User user)
    {
        userRepo.save(user);//saves the information to the user table in database
        return "Successfully Registered";
    }
    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user = userRepo.findByUsername(u.getUsername());//here the User class can be used cause first the User class is refered to make the database table but now its free so we can use this User class and get the values from user table and store in it
        if(user == null)
        {
            return "User Not Found";
        }
        if(!user.getPassword().equals(u.getPassword()))//here user.getPassword().equals(u.getPassword()) because it checks the userpassword with the login user entered password if it equals then condition passes but if it is not equal so here we use the ! which is negation so if it is not equal then if block runs
        {
            return "Password Incorrect";
        }
        if(!user.getRole().equals(u.getRole()))//same as the password
        {
            return "Role Not Found";
        }
        return String.valueOf(user.getId());//String.valueOf(user.getId()) it is used to convert the user id into string because we dont want to use that integer for arithmetic operations
    }
    @GetMapping("/get-details/{id}")//here /get-details/{id} is the api key and the get-details is given from the frontend
    public DisplayDto display(@PathVariable int id)//here we use the get method so we use the @pathvariable and this is the single information so we create a new variable id
    {
        User user = userRepo.findById(id)
                .orElseThrow(()->new RuntimeException("User Not Found"));//here we get the user information by id all the 7 informations
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());//sets the username in displaydto from user table
        displayDto.setBalance(user.getBalance());//same
        return displayDto;
    }
    @PostMapping("/update")
    public String update (@RequestBody UpdateDto obj)
    {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(()-> new RuntimeException("User not found"));
        if(obj.getKey().equalsIgnoreCase( "name"))
        {
            if(user.getName().equalsIgnoreCase(obj.getValue())) return "Name cannot be same";
            user.setName(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase( "password"))
        {
            if(user.getPassword().equals(obj.getValue())) return "Password cannot be same";
            user.setPassword(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase( "email"))
        {
            if(user.getEmail().equalsIgnoreCase(obj.getValue())) return "Email cannot be same";
            User user2= userRepo.findByEmail(obj.getValue());
            if(user2 != null) return "Email already exists";
            user.setEmail(obj.getValue());
        }
         else{
             return "Invalid value";
        }
         userRepo.save(user);
         return "update completed Successfully";
        }
       @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user,@PathVariable int adminId)
    {
        History h1 = new History();
        h1.setDescription("Admin"+adminId+" created User"+user.getUsername());
        historyRepo.save(h1);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(user.getBalance());//here we update the old balance in transaction table
        t.setCurrBalance(user.getBalance());//new updated value
        t.setDescription("Rs "+user.getBalance()+" Deposited Successfully");
        t.setUserId(user.getId());//the user id of the user is given to the transaction table
        transactionRepo.save(t);
        return "User added successfully";
    }
       @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy,@RequestParam String order)
       {
            Sort sort;
           if (order.equalsIgnoreCase("desc")){
               sort =Sort.by(sortBy).descending();
           }
           else
           {
               sort = Sort.by(sortBy).ascending();
           }
           return userRepo.findAllByRole("customer",sort);
       }
    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword)
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }
    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId, @PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(()->new RuntimeException("user not found"));
        if(user.getBalance()>0)
        {
            return "Please empty account to delete";
        }
        History h1 = new History();
        h1.setDescription("Admin"+adminId+" deleted user"+user.getUsername());
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User deleted successfully";

    }
    @GetMapping("/histories")
    public List<History> giveHistory()
    {
        return historyRepo.findAll();
    }
}

