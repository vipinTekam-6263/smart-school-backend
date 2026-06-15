package com.dollop.smartschoolbharat.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.exception.UsernameNotFoundException;
import com.dollop.smartschoolbharat.repository.UserRepository;
import com.dollop.smartschoolbharat.security.CustomUserDetails;


@Service
public class CustomUserDetailsServiceImpl implements UserDetailsService {

   @Autowired
   private  UserRepository userRepository;

    public CustomUserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

    	
        System.out.println("🔥 LOAD USER CALLED WITH: " + username);
        
        User user = userRepository.findByEmailOrMobile(username, username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found with mobile: " + username));

        List<GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_"+ user.getRole().name()));

//        return new org.springframework.security.core.userdetails.User(
//                user.getEmail()!=null ? user.getEmail() :user.getMobile() ,
//                user.getPassword(),
//                user.getIsActive(),
//                true,
//                true,
//                true,
//                authorities
//        );
      //  return new CustomUserDetails(user); 
        return new CustomUserDetails(user);
    }
}
