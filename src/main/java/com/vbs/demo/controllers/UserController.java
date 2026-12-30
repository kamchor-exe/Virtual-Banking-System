package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin (origins = "*") // used to allow portmapping (* -> any port can communicate with any port)

public class UserController {

    @Autowired // used to create a object of Interface.
    UserRepo userRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user) { // request body used in PostMapping
        userRepo.save(user);
        return "Registerd successfully!";
    }


    @PostMapping("/login")
    public String login(@RequestBody LoginDto u) {
        User user = userRepo.findByUsername(u.getUsername());
        if (user == null) {
            return "User not found";
        }
        if (!u.getPassword().equals(user.getPassword())) {
            return "Password Incorrect";
        }
        if (!u.getRole().equals(user.getRole())) {
            return "Role Incorrect";
        }
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id) {
        User user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()-> new RuntimeException("User not found"));
        if (obj.getKey().equalsIgnoreCase("name")){

            if(obj.getValue().equalsIgnoreCase(user.getName())) return "Cannot use same name";
            user.setName(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("password")) {

            if(obj.getValue().equalsIgnoreCase(user.getPassword())) return "Cannot use same Password";
            user.setPassword(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("Email")) {

            if(obj.getValue().equalsIgnoreCase(user.getName())) return "Cannot use same name";

            User user2 = userRepo.findByEmail(obj.getValue());
            if (user2!= null) return "Same Email Already Exists";

            user.setEmail(obj.getValue());

        }
        else {
            return"Invalid Key";
        }


        userRepo.save((user));
        return "Profile updated successfully!";
    }

    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user, @PathVariable int adminId)
    {
        userRepo.save(user);
        return "User Created Successfully!";
    }

}