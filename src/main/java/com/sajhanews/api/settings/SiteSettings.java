package com.sajhanews.api.settings;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "settings")
public class SiteSettings {

    @Id
    private Integer id = 1;

    @JsonProperty("site_name_en")
    @Column(name = "site_name_en", nullable = false)
    private String siteNameEn = "Sajha News";

    @JsonProperty("site_name_ne")
    @Column(name = "site_name_ne", nullable = false)
    private String siteNameNe = "साझा समाचार";

    private String logo;

    @JsonProperty("logo_size")
    @Column(name = "logo_size")
    private Integer logoSize = 110;

    private String favicon;

    @JsonProperty("about_us_en")
    @Column(name = "about_us_en", columnDefinition = "TEXT")
    private String aboutUsEn;

    @JsonProperty("about_us_ne")
    @Column(name = "about_us_ne", columnDefinition = "TEXT")
    private String aboutUsNe;

    @JsonProperty("privacy_policy_en")
    @Column(name = "privacy_policy_en", columnDefinition = "TEXT")
    private String privacyPolicyEn;

    @JsonProperty("privacy_policy_ne")
    @Column(name = "privacy_policy_ne", columnDefinition = "TEXT")
    private String privacyPolicyNe;

    @JsonProperty("contact_email")
    @Column(name = "contact_email", length = 100)
    private String contactEmail;

    @JsonProperty("contact_phone")
    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @JsonProperty("address_en")
    @Column(name = "address_en")
    private String addressEn;

    @JsonProperty("address_ne")
    @Column(name = "address_ne")
    private String addressNe;

    private String facebook;
    private String instagram;
    private String copyright;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getSiteNameEn() { return siteNameEn; }
    public void setSiteNameEn(String siteNameEn) { this.siteNameEn = siteNameEn; }

    public String getSiteNameNe() { return siteNameNe; }
    public void setSiteNameNe(String siteNameNe) { this.siteNameNe = siteNameNe; }

    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }

    public Integer getLogoSize() { return logoSize; }
    public void setLogoSize(Integer logoSize) { this.logoSize = logoSize; }

    public String getFavicon() { return favicon; }
    public void setFavicon(String favicon) { this.favicon = favicon; }

    public String getAboutUsEn() { return aboutUsEn; }
    public void setAboutUsEn(String aboutUsEn) { this.aboutUsEn = aboutUsEn; }

    public String getAboutUsNe() { return aboutUsNe; }
    public void setAboutUsNe(String aboutUsNe) { this.aboutUsNe = aboutUsNe; }

    public String getPrivacyPolicyEn() { return privacyPolicyEn; }
    public void setPrivacyPolicyEn(String privacyPolicyEn) { this.privacyPolicyEn = privacyPolicyEn; }

    public String getPrivacyPolicyNe() { return privacyPolicyNe; }
    public void setPrivacyPolicyNe(String privacyPolicyNe) { this.privacyPolicyNe = privacyPolicyNe; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getAddressEn() { return addressEn; }
    public void setAddressEn(String addressEn) { this.addressEn = addressEn; }

    public String getAddressNe() { return addressNe; }
    public void setAddressNe(String addressNe) { this.addressNe = addressNe; }

    public String getFacebook() { return facebook; }
    public void setFacebook(String facebook) { this.facebook = facebook; }

    public String getInstagram() { return instagram; }
    public void setInstagram(String instagram) { this.instagram = instagram; }

    public String getCopyright() { return copyright; }
    public void setCopyright(String copyright) { this.copyright = copyright; }
}
