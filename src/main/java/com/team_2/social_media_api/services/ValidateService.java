package com.team_2.social_media_api.services;

public interface ValidateService {
	boolean tagExists(String label);

	boolean usernameAvailable(String username);

	boolean usernameExists(String username);

}
