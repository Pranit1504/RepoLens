package com.repo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.repo.dto.UserDto;
import com.repo.models.User;
import com.repo.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService{
	
	@Autowired
	private UserRepository userRepository;

	@Override
	public User saveUser(User user) {
		return userRepository.save(user);
	}

	@Override
	public List<User> fetchByUserList() {
		return userRepository.findAll();
	}

	@Override
	public User updateUser(User user, int id) {

	    User existingUser = userRepository.findById(id)
	        .orElseThrow(() -> new RuntimeException("User not found"));

	    existingUser.setEmail(user.getEmail());
	    existingUser.setName(user.getName());
	    existingUser.setGithubUserName(user.getGithubUserName());

	    return userRepository.save(existingUser);
	}

	@Override
	public void deleteById(int id) {
		userRepository.deleteById(id);
	}

	@Override
	public User getUserById(int id) {
		Optional<User> u= userRepository.findById(id);
		User us = u.get();
		return us;
	}

}
