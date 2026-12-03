package com.example.jwt.repository;

import com.example.jwt.enity.ColorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColorRepository extends JpaRepository<ColorEntity, Integer> {
}
