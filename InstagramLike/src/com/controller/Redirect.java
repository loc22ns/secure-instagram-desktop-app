package com.controller;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class Redirect {
	public void redirectPage(String resource, javafx.scene.control.Button button) throws IOException {
		Parent view = FXMLLoader.load(getClass().getResource(resource));
		Stage stage = (Stage) button.getScene().getWindow();
		if (stage == null) {
            System.err.println("Stage is null. Make sure the node is attached to a scene.");
            return;
        }
		stage.setScene(new Scene(view));
		stage.show();
	}
}
