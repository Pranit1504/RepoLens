package com.repo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.repo.dto.UserDto;
import com.repo.models.User;
import com.repo.service.UserService;

@RestController
public class UserController {
	@Autowired
	private UserService userService;
	
	@PostMapping("/users")
	public User saveUser(@RequestBody User user) {
		return userService.saveUser(user);
	}
	
	@GetMapping("/users/{id}")
	public String getUser(@PathVariable("id") int id) {
		User u = userService.getUserById(id);
		if(u==null) {
			return "User not found";
		}
		else
			return "User:"+u;
		
	}
	
	@GetMapping("/users")
	public List<User> fetchUsers(){
		return userService.fetchByUserList();
	}
	
	@PutMapping("/users/{id}")
	public User updateUser(@RequestBody User user,@PathVariable("id")int userId ) {
		return userService.updateUser(user, userId);
		
	}
	
	@DeleteMapping("/users/{id}")
	public String DeleteUser(@PathVariable("id")int id){
		userService.deleteById(id);
		return "User deleted Successfully";
		
	}
	

}
