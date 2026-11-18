package com.sajhanews.api.advertisements;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdvertisementRepository extends JpaRepository<Advertisement, Integer> {
    List<Advertisement> findAllByOrderByIdDesc();
    List<Advertisement> findByStatusOrderByIdDesc(Integer status);
}
