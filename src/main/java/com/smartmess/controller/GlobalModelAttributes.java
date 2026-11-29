package com.smartmess.controller;

import com.smartmess.entity.User;
import com.smartmess.security.CustomUserDetails;
import com.smartmess.service.MessSettingService;
import com.smartmess.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserService userService;
    private final MessSettingService settingService;

    public GlobalModelAttributes(UserService userService, MessSettingService settingService) {
        this.userService = userService;
        this.settingService = settingService;
    }

    @ModelAttribute("currentUser")
    public User currentUser(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof CustomUserDetails cud) {
            return userService.findById(cud.getId());
        }
        return null;
    }

    @ModelAttribute("messName")
    public String messName() {
        return settingService.getSetting(MessSettingService.KEY_MESS_NAME, "AU MESS MATE — Andhra University Engineering Hostels");
    }
}
