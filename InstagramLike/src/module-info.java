/**
 * 
 */
/**
 * @author ASUS
 *
 */
module InstagramLike {
	requires javafx.graphics;
	requires javafx.fxml;
	requires javafx.controls;
	requires json.simple;
	requires java.rmi;
	requires Java.WebSocket;
	requires java.desktop;
	requires javafx.media;
	requires org.apache.tomcat.embed.core;
	
	
	
	exports com.application;
	opens com.application to javafx.fxml;
    opens com.controller to javafx.fxml;

    // Cho phép module java.rmi truy cập package com.interfaces
    exports com.interfaces to java.rmi;
}