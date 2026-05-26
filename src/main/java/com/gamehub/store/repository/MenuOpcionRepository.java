package com.gamehub.store.repository;

import com.gamehub.store.model.MenuOpcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MenuOpcionRepository extends JpaRepository<MenuOpcion, Long> {

    List<MenuOpcion> findByPadreIsNullOrderByOrdenAsc();

    @Query("SELECT m FROM MenuOpcion m WHERE m.padre.id = :padreId ORDER BY m.orden ASC")
    List<MenuOpcion> findByPadreIdOrderByOrdenAsc(Long padreId);
}
