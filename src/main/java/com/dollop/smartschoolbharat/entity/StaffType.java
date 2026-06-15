package com.dollop.smartschoolbharat.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(
	    name = "staff_types",
	    uniqueConstraints = @UniqueConstraint(columnNames = {"name","school_id"})
	)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class StaffType extends Auditor {
	
	 	@Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false)
	    private String name;   

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "school_id", nullable = false)
	    private School school;

	    @Column(nullable = false)
	    private Boolean active = true;
	

}
