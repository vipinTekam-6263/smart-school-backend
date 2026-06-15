package com.dollop.smartschoolbharat.security;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.enums.RoleType;

import lombok.Data;
@Data

public class CustomUserDetails  implements UserDetails{
	
	private static final long serialVersionUID = 1L;
	 private Long userId;       
	    private String username;
	    private String password;
	    private boolean active;
	    private RoleType role;
	    
	    private Long SchoolId;
	public Collection<? extends GrantedAuthority>authorities;
	
	public CustomUserDetails(User user) {

	    this.userId = user.getId();


	    this.username = user.getEmail() != null
	            ? user.getEmail()
	            : user.getMobile();

	    this.password = user.getPassword();

//	    this.active = user.getIsActive();  // make sure this method exists

	    this.authorities =
	            List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
	}

	@Override
	public @Nullable String getPassword() {
return password;
	}
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

	@Override
	public String getUsername() {
		// TODO Auto-generated method stub
		return username;
	}
    @Override
    public boolean isEnabled() {
        return active;   
    }
    
    @Override
    public boolean isAccountNonExpired() { return true;
    }
    @Override 
    public boolean isAccountNonLocked()
    { return true;
    }
    @Override
    public boolean isCredentialsNonExpired() 
    { return true; }

}
