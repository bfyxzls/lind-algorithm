package com.lind.foundation.unitest;

public class UserDTO {

	private String id;

	private String username;

	public UserDTO(String id, String username) {
		this.id = id;
		this.username = username;
	}

	public UserDTO() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

}
