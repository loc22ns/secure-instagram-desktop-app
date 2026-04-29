package com.service;

import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

import com.interfaces.UserQueryService;
import com.repository.*;
import com.model.User;

public class UserSearchServiceImpl extends UnicastRemoteObject implements UserQueryService {

	private List<User> users;

	public UserSearchServiceImpl() throws Exception {
		super();
	}

	@Override
	public List<User> searchUsers() {
		try {
			users = new Lists().getUsers();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return users;
	}
}
