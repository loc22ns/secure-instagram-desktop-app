package com.controller;

import com.model.Post;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

public class PostItemController {
	@FXML
	private javafx.scene.image.ImageView avatar;

	@FXML
	private ImageView commentBtn;

	@FXML
	private Text contents;

	@FXML
	private javafx.scene.control.Label countLike;

	@FXML
	private Label date;

	@FXML
	private Text uploadPerson;

	@FXML
	private javafx.scene.image.ImageView imgPost;

	@FXML
	private javafx.scene.image.ImageView shareBtn;

	@FXML
	private javafx.scene.image.ImageView tymBtn;

	@FXML
	private javafx.scene.control.Label loader;

	private Post post;

	public void setDataPost(Post post) {
		countLike.setText("5 lượt thích");

		date.setText(post.getTime());
		date.wrapTextProperty();

		loader.setText(post.getUser().getUsername());

	    imgPost.setImage(new Image(getClass().getResource("/assets/" + post.getImageSrc()).toExternalForm()));

		contents.setText(post.getContentPost());

		avatar.setImage(
	            new Image(getClass().getResource("/assets/" + post.getUser().getProfile_picture()).toExternalForm()));

		uploadPerson.setText(post.getUser().getUsername());

	}

}
