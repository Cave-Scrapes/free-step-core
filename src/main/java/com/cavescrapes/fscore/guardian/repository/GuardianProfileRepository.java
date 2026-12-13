package com.cavescrapes.fscore.guardian.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cavescrapes.fscore.guardian.entity.GuardianProfile;

public interface GuardianProfileRepository extends JpaRepository<GuardianProfile, UUID> {
}
