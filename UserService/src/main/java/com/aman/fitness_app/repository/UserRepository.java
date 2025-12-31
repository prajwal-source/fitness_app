package com.aman.fitness_app.repository;

import com.aman.fitness_app.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<Users,String> {
    Boolean existsByEmail(String email);
}