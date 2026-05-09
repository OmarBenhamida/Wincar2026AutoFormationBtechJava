package com.benhamida.wincar.auth.model;

import lombok.Data;

@Data
public class Collaborateur {

	private Long id;

	private String nom;

	private String prenom;

	private String email;

	private String telephone;
	
	private String username;

	private String password;

	private String role;
}
