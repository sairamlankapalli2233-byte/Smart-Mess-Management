package com.smartmess.repository;

import com.smartmess.entity.MessSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MessSettingRepository extends JpaRepository<MessSetting, Long> {

    Optional<MessSetting> findBySettingKey(String settingKey);
}
