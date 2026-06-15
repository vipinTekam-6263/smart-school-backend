	
	package com.dollop.smartschoolbharat.filter;
	
	import java.io.IOException;
	
	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
	import org.springframework.security.core.context.SecurityContextHolder;
	import org.springframework.security.core.userdetails.UserDetails;
	import org.springframework.security.core.userdetails.UserDetailsService;
	import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
	import org.springframework.stereotype.Component;
	import org.springframework.web.filter.OncePerRequestFilter;
	
	import com.dollop.smartschoolbharat.util.JwtUtils;
	
	import jakarta.servlet.FilterChain;
	import jakarta.servlet.ServletException;
	import jakarta.servlet.http.HttpServletRequest;
	import jakarta.servlet.http.HttpServletResponse;
	
	@Component
	public class SecurityFilter extends OncePerRequestFilter {
	
		
		
	    @Autowired
	    private JwtUtils jwtUtils;
	
	    @Autowired
	    private UserDetailsService userDetailService;
	
	    @Override
	    protected void doFilterInternal(HttpServletRequest request,
	                                    HttpServletResponse response,
	                                    FilterChain filterChain)
	            throws ServletException, IOException {
	
	    	
	    	System.out.println("REQUEST PATH => " + request.getRequestURI());
	        System.out.println("AUTH HEADER => " + request.getHeader("Authorization"));
	        
	        String path = request.getRequestURI();
	    	System.out.println("FILTER HIT => " + path);
	
	        // Public endpoints skip
	        if (path.startsWith("/api/auth") || path.startsWith("/api/auth/verify-otp"))  {
	            filterChain.doFilter(request, response);
	            return;
	        }
	
	        String header = request.getHeader("Authorization");
	
	        if (header != null && header.startsWith("Bearer ")) {
	
	            String token = header.substring(7);
	
	            String username = jwtUtils.getUsername(token);
	
	            if (username != null &&
	                SecurityContextHolder.getContext().getAuthentication() == null) {
	
	                UserDetails userDetails =
	                        userDetailService.loadUserByUsername(username);
	                
	                // 🔥 DEBUG PRINTS YAHAN LAGAO
	                System.out.println("USERNAME FROM TOKEN => " + username);
	                System.out.println("USERDETAILS USERNAME => " + userDetails.getUsername());
	                System.out.println("VALID TOKEN => " + jwtUtils.validateToken(token, userDetails));
	
	                if (jwtUtils.validateToken(token, userDetails)) {
	
	                    UsernamePasswordAuthenticationToken auth =
	                            new UsernamePasswordAuthenticationToken(
	                                    userDetails,
	                                    null,
	                                    userDetails.getAuthorities());
	                    
	                    auth.setDetails(
	                            new WebAuthenticationDetailsSource()
	                                    .buildDetails(request)
	                    );
	
	                    SecurityContextHolder.getContext().setAuthentication(auth);
	                    
	                    // 👇 YAHAN LAGANA HAI
	                    System.out.println("AUTHORITIES => " +
	                        SecurityContextHolder.getContext()
	                            .getAuthentication()
	                            .getAuthorities());
	                }
	            }
	        }
	
	        filterChain.doFilter(request, response);
	    }
	}
