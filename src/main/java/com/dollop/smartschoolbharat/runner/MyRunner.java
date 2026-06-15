package com.dollop.smartschoolbharat.runner;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import com.dollop.smartschoolbharat.entity.District;
import com.dollop.smartschoolbharat.entity.States;
import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.enums.RoleType;
import com.dollop.smartschoolbharat.enums.UserStatus;
import com.dollop.smartschoolbharat.repository.DistrictRepository;
import com.dollop.smartschoolbharat.repository.StateRepository;
import com.dollop.smartschoolbharat.repository.UserRepository;


@Component
public class MyRunner implements CommandLineRunner {

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private BCryptPasswordEncoder encoder;
	
	@Autowired
	private DistrictRepository districtRepository;
	
	@Autowired
	private StateRepository stateRepository;

	@Override
    public void run(String... args) {

        States state = stateRepository.findBystateName("DEFAULT_STATE")
                .orElseGet(() -> {
                    States s = new States();
                    s.setStateName("DEFAULT_STATE");
                    return stateRepository.save(s);
                });

        District district = districtRepository.findByDistrictName("DEFAULT_DISTRICT")
                .orElseGet(() -> {
                    District d = new District();
                    d.setDistrictName("DEFAULT_DISTRICT");
                    d.setState(state);
                    return districtRepository.save(d);
                });

        if (userRepository.count() == 0) {

            User admin = User.builder()
                    .name("Admin")
                    .mobile("9876543210")
                    .email("admin@gmail.com")
                    .password(encoder.encode("Admin@123"))
                    .role(RoleType.SUPER_ADMIN)
                    .status(UserStatus.ACTIVE)
                    .isDeleted(false)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            userRepository.save(admin);
        }
    }

	}
//
//	private void addAddress() {
//		if (addressRepository.count() == 0) {
//			List<Address> addressList = new ArrayList<>();
//			// Assigning 4 villages per Sarpanch (40 Total)
//			addressList.add(new Address(null, "India", "Madhya Pradesh", "Indore", "Block A", "Indore", "Rau",
//					"Post Office Rau"));
//			addressList.add(new Address(null, "India", "Madhya Pradesh", "Indore", "Block A", "Indore", "Sanwer",
//					"Post Office Sanwer"));
//			addressList.add(new Address(null, "India", "Madhya Pradesh", "Indore", "Block A", "Indore", "Kanadia",
//					"Post Office Kanadia"));
//			addressList.add(new Address(null, "India", "Madhya Pradesh", "Bhopal", "Block B", "Bhopal", "Kolar",
//					"Post Office Kolar"));
//			addressList.add(new Address(null, "India", "Madhya Pradesh", "Bhopal", "Block B", "Bhopal", "Misrod",
//					"Post Office Misrod"));
//			addressList.add(new Address(null, "India", "Madhya Pradesh", "Bhopal", "Block B", "Bhopal", "Bagsewaniya",
//					"Post Office Bagsewaniya"));
//
//			addressList.add(new Address(null, "India", "Maharashtra", "Pune", "Block C", "Pune", "Mulshi",
//					"Post Office Mulshi"));
//			addressList.add(new Address(null, "India", "Maharashtra", "Pune", "Block C", "Pune", "Shivane",
//					"Post Office Shivane"));
//			addressList.add(new Address(null, "India", "Maharashtra", "Pune", "Block C", "Pune", "Wagholi",
//					"Post Office Wagholi"));
//			addressList.add(new Address(null, "India", "Maharashtra", "Mumbai", "Block D", "Mumbai", "Dahisar",
//					"Post Office Dahisar"));
//			addressList.add(new Address(null, "India", "Maharashtra", "Mumbai", "Block D", "Mumbai", "Goregaon",
//					"Post Office Goregaon"));
//			addressList.add(new Address(null, "India", "Maharashtra", "Mumbai", "Block D", "Mumbai", "Vikhroli",
//					"Post Office Vikhroli"));
//
//			addressList.add(new Address(null, "India", "Rajasthan", "Jaipur", "Block E", "Jaipur", "Chomu",
//					"Post Office Chomu"));
//			addressList.add(new Address(null, "India", "Rajasthan", "Jaipur", "Block E", "Jaipur", "Jobner",
//					"Post Office Jobner"));
//			addressList.add(
//					new Address(null, "India", "Rajasthan", "Jaipur", "Block E", "Jaipur", "Amer", "Post Office Amer"));
//			addressList.add(new Address(null, "India", "Rajasthan", "Jodhpur", "Block F", "Jodhpur", "Mandore",
//					"Post Office Mandore"));
//			addressList.add(new Address(null, "India", "Rajasthan", "Jodhpur", "Block F", "Jodhpur", "Osian",
//					"Post Office Osian"));
//
//			addressList.add(new Address(null, "India", "Uttar Pradesh", "Lucknow", "Block G", "Lucknow", "Kakori",
//					"Post Office Kakori"));
//			addressList.add(new Address(null, "India", "Uttar Pradesh", "Lucknow", "Block G", "Lucknow", "Malihabad",
//					"Post Office Malihabad"));
//			addressList.add(new Address(null, "India", "Uttar Pradesh", "Lucknow", "Block G", "Lucknow", "Gosainganj",
//					"Post Office Gosainganj"));
//			addressList.add(new Address(null, "India", "Uttar Pradesh", "Varanasi", "Block H", "Varanasi", "Chiraigaon",
//					"Post Office Chiraigaon"));
//			addressList.add(new Address(null, "India", "Uttar Pradesh", "Varanasi", "Block H", "Varanasi", "Lohta",
//					"Post Office Lohta"));
//
//			addressList.add(new Address(null, "India", "Gujarat", "Ahmedabad", "Block I", "Ahmedabad", "Sanand",
//					"Post Office Sanand"));
//			addressList.add(new Address(null, "India", "Gujarat", "Ahmedabad", "Block I", "Ahmedabad", "Dholka",
//					"Post Office Dholka"));
//			addressList.add(new Address(null, "India", "Gujarat", "Ahmedabad", "Block I", "Ahmedabad", "Viramgam",
//					"Post Office Viramgam"));
//			addressList.add(new Address(null, "India", "Gujarat", "Surat", "Block J", "Surat", "Palsana",
//					"Post Office Palsana"));
//			addressList.add(new Address(null, "India", "Gujarat", "Surat", "Block J", "Surat", "Bardoli",
//					"Post Office Bardoli"));
//
//			addressList.add(new Address(null, "India", "West Bengal", "Kolkata", "Block K", "Kolkata", "Sonarpur",
//					"Post Office Sonarpur"));
//			addressList.add(new Address(null, "India", "West Bengal", "Kolkata", "Block K", "Kolkata", "Baruipur",
//					"Post Office Baruipur"));
//			addressList.add(new Address(null, "India", "West Bengal", "Kolkata", "Block K", "Kolkata", "Bhangar",
//					"Post Office Bhangar"));
//			addressList.add(new Address(null, "India", "West Bengal", "Darjeeling", "Block L", "Darjeeling", "Kurseong",
//					"Post Office Kurseong"));
//			addressList.add(new Address(null, "India", "West Bengal", "Darjeeling", "Block L", "Darjeeling", "Sukna",
//					"Post Office Sukna"));
//
//			addressList.add(new Address(null, "India", "Tamil Nadu", "Chennai", "Block M", "Chennai", "Tambaram",
//					"Post Office Tambaram"));
//			addressList.add(new Address(null, "India", "Tamil Nadu", "Chennai", "Block M", "Chennai", "Velachery",
//					"Post Office Velachery"));
//			addressList.add(new Address(null, "India", "Tamil Nadu", "Chennai", "Block M", "Chennai", "Avadi",
//					"Post Office Avadi"));
//			addressList.add(new Address(null, "India", "Tamil Nadu", "Coimbatore", "Block N", "Coimbatore", "Pollachi",
//					"Post Office Pollachi"));
//			addressList.add(new Address(null, "India", "Tamil Nadu", "Coimbatore", "Block N", "Coimbatore",
//					"Mettupalayam", "Post Office Mettupalayam"));
//
//			addressList.add(
//					new Address(null, "India", "Kerala", "Kochi", "Block O", "Kochi", "Aluva", "Post Office Aluva"));
//			addressList.add(new Address(null, "India", "Kerala", "Kochi", "Block O", "Kochi", "Edappally",
//					"Post Office Edappally"));
//			addressList.add(new Address(null, "India", "Kerala", "Kochi", "Block O", "Kochi", "Tripunithura",
//					"Post Office Tripunithura"));
//			addressList.add(new Address(null, "India", "Kerala", "Thiruvananthapuram", "Block P", "Thiruvananthapuram",
//					"Nedumangad", "Post Office Nedumangad"));
//
//			addressList.add(new Address(null, "India", "Punjab", "Amritsar", "Block Q", "Amritsar", "Majitha",
//					"Post Office Majitha"));
//			addressList.add(new Address(null, "India", "Punjab", "Amritsar", "Block Q", "Amritsar", "Rayya",
//					"Post Office Rayya"));
//			addressList.add(new Address(null, "India", "Punjab", "Amritsar", "Block Q", "Amritsar", "Jandiala",
//					"Post Office Jandiala"));
//			addressList.add(new Address(null, "India", "Punjab", "Ludhiana", "Block R", "Ludhiana", "Khanna",
//					"Post Office Khanna"));
//			addressList.add(new Address(null, "India", "Punjab", "Ludhiana", "Block R", "Ludhiana", "Samrala",
//					"Post Office Samrala"));
//
//			addressRepository.saveAll(addressList);
//		}
//	}
//

