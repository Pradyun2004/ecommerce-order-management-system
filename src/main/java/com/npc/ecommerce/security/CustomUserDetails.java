package com.npc.ecommerce.security;
import java.util.Collection;
//package com.npc.ecommerce.entity.Users;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.npc.ecommerce.entity.Users;


public class CustomUserDetails implements UserDetails{
	
	private Users users;

	public CustomUserDetails(Users users) {
	    this.users = users;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		
	    return List.of(new SimpleGrantedAuthority("ROLE_" + users.getRole()));

	}

	@Override
	public @Nullable String getPassword() {
		return users.getPassword();
	}

	@Override
	public String getUsername() {
		return users.getUsername();
	}

}
