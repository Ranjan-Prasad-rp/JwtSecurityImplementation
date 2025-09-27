package com.example.jwtpractice.Repository;

import com.example.jwtpractice.Entity.UserJwt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<UserJwt,Long> {
    Optional<UserJwt> findByEmail(String email);
}
