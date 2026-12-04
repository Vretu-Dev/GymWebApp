package com.example.gymwebapp.repository;

import com.example.gymwebapp.model.User;
import com.example.gymwebapp.model.UserMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserMembershipRepository extends JpaRepository<UserMembership, Long> {

    Optional<UserMembership> findByUser(User user);
}
