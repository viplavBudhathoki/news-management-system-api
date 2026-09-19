package com.sajhanews.api.categories;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JsonProperty("name_en")
    @Column(name = "name_en", nullable = false, length = 100)
    private String nameEn;

    @JsonProperty("name_ne")
    @Column(name = "name_ne", nullable = false, length = 100)
    private String nameNe;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameNe() { return nameNe; }
    public void setNameNe(String nameNe) { this.nameNe = nameNe; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
}
