package com.interfaces;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Callback extends Remote {
	void notifyLoginState(String notify) throws RemoteException;
}
