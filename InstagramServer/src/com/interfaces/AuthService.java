package com.interfaces;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AuthService extends Remote {
	void login(String username, String password, Callback callback) throws RemoteException;
//	void logout();
}
