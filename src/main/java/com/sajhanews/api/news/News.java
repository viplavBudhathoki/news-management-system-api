package com.sajhanews.api.news;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.sajhanews.api.categories.Category;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "news")
public class News {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JsonProperty("category_id")
    @Column(name = "category_id", nullable = false)
    private Integer categoryId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", insertable = false, updatable = false)
    private Category category;

    @JsonProperty("title_en")
    @Column(name = "title_en", nullable = false)
    private String titleEn;

    @JsonProperty("title_ne")
    @Column(name = "title_ne", nullable = false)
    private String titleNe;

    @JsonProperty("summary_en")
    @Column(name = "summary_en", columnDefinition = "TEXT")
    private String summaryEn;

    @JsonProperty("summary_ne")
    @Column(name = "summary_ne", columnDefinition = "TEXT")
    private String summaryNe;

    @JsonProperty("content_en")
    @Column(name = "content_en", nullable = false, columnDefinition = "LONGTEXT")
    private String contentEn;

    @JsonProperty("content_ne")
    @Column(name = "content_ne", nullable = false, columnDefinition = "LONGTEXT")
    private String contentNe;

    @JsonProperty("featured_image")
    @Column(name = "featured_image")
    private String featuredImage;

    @JsonProperty("is_featured")
    @Column(name = "is_featured")
    private Integer isFeatured = 0;

    @JsonProperty("is_breaking")
    @Column(name = "is_breaking")
    private Integer isBreaking = 0;

    private Integer published = 1;

    @JsonProperty("published_at")
    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @JsonProperty("created_at")
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (publishedAt == null) publishedAt = now;
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @JsonProperty("category_name_en")
    public String getCategoryNameEn() {
        return category != null ? category.getNameEn() : null;
    }

    @JsonProperty("category_name_ne")
    public String getCategoryNameNe() {
        return category != null ? category.getNameNe() : null;
    }

    @JsonProperty("category_slug")
    public String getCategorySlug() {
        return category != null ? category.getSlug() : null;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getTitleEn() { return titleEn; }
    public void setTitleEn(String titleEn) { this.titleEn = titleEn; }

    public String getTitleNe() { return titleNe; }
    public void setTitleNe(String titleNe) { this.titleNe = titleNe; }

    public String getSummaryEn() { return summaryEn; }
    public void setSummaryEn(String summaryEn) { this.summaryEn = summaryEn; }

    public String getSummaryNe() { return summaryNe; }
    public void setSummaryNe(String summaryNe) { this.summaryNe = summaryNe; }

    public String getContentEn() { return contentEn; }
    public void setContentEn(String contentEn) { this.contentEn = contentEn; }

    public String getContentNe() { return contentNe; }
    public void setContentNe(String contentNe) { this.contentNe = contentNe; }

    public String getFeaturedImage() { return featuredImage; }
    public void setFeaturedImage(String featuredImage) { this.featuredImage = featuredImage; }

    public Integer getIsFeatured() { return isFeatured; }
    public void setIsFeatured(Integer isFeatured) { this.isFeatured = isFeatured; }

    public Integer getIsBreaking() { return isBreaking; }
    public void setIsBreaking(Integer isBreaking) { this.isBreaking = isBreaking; }

    public Integer getPublished() { return published; }
    public void setPublished(Integer published) { this.published = published; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
