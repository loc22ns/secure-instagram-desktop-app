package com.interfaces;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

import com.model.User;

public interface UserQueryService extends Remote {
	List<User> searchUsers() throws RemoteException;

}
