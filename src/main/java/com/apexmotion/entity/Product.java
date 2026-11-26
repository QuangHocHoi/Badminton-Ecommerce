package com.apexmotion.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.lettuce.core.dynamic.annotation.CommandNaming.Strategy;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table (name = "products")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Product {
	@Id
	@GeneratedValue (strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne (fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id", nullable = false)
	private Category category;
	@Column(nullable = false, length = 200)
	private String name;
	@Column(nullable = false, unique = true, length = 200)
	private String slug;
	@Column(columnDefinition = "TEXT")
	private String description;
	@Column (length = 100)
	private String brand;
	@Column (name = "base_price", nullable = false, precision = 12, scale = 0)
	private BigDecimal basePrice;
	@Column(name = "thumbnail_url",length = 200)
	private String thumbnailUrl;
	@Builder.Default
	@Column(name="is_active",nullable = false)
	private Boolean isActive = true;
	@Builder.Default
	@Column (name="avg_rating", nullable = false)
	private Double avgRating = 0.0;
	@Builder.Default
	@Column (name="review_coung", nullable = false)
	private Integer reviewCount = 0;
	
    // cascade = ALL: save/delete Product thì tự save/delete các variant theo
    // orphanRemoval = true: xóa variant khỏi list -> Hibernate DELETE dòng đó trong DB
	@Column (name="create_at", updatable = false)
	private LocalDateTime createAt;
	@Column (name="update_at")
	private LocalDateTime updateAt;
	@PrePersist
	protected void onCreate() {
		createAt = LocalDateTime.now();
		updateAt = createAt;
	}
	@PreUpdate
	protected void onUpdate() {
		updateAt = LocalDateTime.now();
	}
}
