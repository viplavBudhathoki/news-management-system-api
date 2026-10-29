package com.sajhanews.api.gallery;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "gallery")
public class GalleryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JsonProperty("title_en")
    @Column(name = "title_en", nullable = false)
    private String titleEn;

    @JsonProperty("title_ne")
    @Column(name = "title_ne", nullable = false)
    private String titleNe;

    @JsonProperty("alt_text_en")
    @Column(name = "alt_text_en")
    private String altTextEn;

    @JsonProperty("alt_text_ne")
    @Column(name = "alt_text_ne")
    private String altTextNe;

    @JsonProperty("image_url")
    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @JsonIgnore
    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "gallery_id", referencedColumnName = "id", insertable = false, updatable = false)
    @OrderBy("id ASC")
    private List<GalleryPhoto> photoList = new ArrayList<>();

    @JsonProperty("created_at")
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    @JsonProperty("photos")
    public List<GalleryPhoto> getPhotos() {
        if (photoList != null && !photoList.isEmpty()) {
            return photoList;
        }
        if (imageUrl != null && !imageUrl.isBlank()) {
            return List.of(new GalleryPhoto(null, imageUrl));
        }
        return List.of();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitleEn() { return titleEn; }
    public void setTitleEn(String titleEn) { this.titleEn = titleEn; }

    public String getTitleNe() { return titleNe; }
    public void setTitleNe(String titleNe) { this.titleNe = titleNe; }

    public String getAltTextEn() { return altTextEn; }
    public void setAltTextEn(String altTextEn) { this.altTextEn = altTextEn; }

    public String getAltTextNe() { return altTextNe; }
    public void setAltTextNe(String altTextNe) { this.altTextNe = altTextNe; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public List<GalleryPhoto> getPhotoList() { return photoList; }
    public void setPhotoList(List<GalleryPhoto> photoList) { this.photoList = photoList; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
