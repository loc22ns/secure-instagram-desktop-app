package com.interfaces;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ProfileService extends Remote {
	String detailProfile(int idProfile) throws RemoteException;
}
