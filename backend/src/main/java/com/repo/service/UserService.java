package com.repo.service;

import java.util.List;

import com.repo.dto.UserDto;
import com.repo.models.User;

public interface UserService {
	public User saveUser(User user);
	public User getUserById(int id);
	public List<User> fetchByUserList();
	public User updateUser(User user,int id);
	public void deleteById(int id);

}
