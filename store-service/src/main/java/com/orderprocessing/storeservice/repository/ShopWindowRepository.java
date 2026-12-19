package com.orderprocessing.storeservice.repository;

import com.orderprocessing.storeservice.model.ShopWindow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopWindowRepository extends JpaRepository<ShopWindow, Short> {
}
