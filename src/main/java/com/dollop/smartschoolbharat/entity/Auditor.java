	package com.dollop.smartschoolbharat.entity;
	
	import java.time.LocalDateTime;
	
	import jakarta.persistence.Column;
	import jakarta.persistence.MappedSuperclass;
	import jakarta.persistence.PrePersist;
	import jakarta.persistence.PreUpdate;
	import lombok.AllArgsConstructor;
	import lombok.Builder;
	import lombok.Data;
	import lombok.NoArgsConstructor;
	import lombok.experimental.SuperBuilder;
	
	@Data
	@MappedSuperclass
	@SuperBuilder
	
	@AllArgsConstructor
	@NoArgsConstructor
	
	public  class Auditor {
		@Column(name = "created_at", nullable = false, updatable = false)
	    private LocalDateTime createdAt;
	
	    @Column(name = "updated_at")
	    private LocalDateTime updatedAt;
	    
	    @Column(name = "created_by", updatable = false)
	    private Long createdBy;
	
	    @Column(name = "updated_by")
	    private Long updatedBy;
	    @Builder.Default
	    @Column(columnDefinition = "boolean default false")
	    private Boolean isDeleted = false;
	    
	//    @Column(nullable = false)
	//    private Boolean isActive = true;
	
	    @PrePersist
	    protected void onCreate() {
	        this.createdAt = LocalDateTime.now();
	    }
	
	    @PreUpdate
	    protected void onUpdate() {
	        this.updatedAt = LocalDateTime.now();
	    }
	
	}
