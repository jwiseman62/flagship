package com.flagship.sdk;

import com.flagship.apikey.ApiKeyPrincipal;
import com.flagship.flag.FlagService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Called by customer applications (not people), authenticated with X-API-Key.
 * The key decides the environment, so the URL doesn't need one.
 */
@RestController
@RequestMapping("/api/v1/sdk")
@SecurityRequirement(name = "apiKey")
public class SdkController {

    private final FlagService flags;

    public SdkController(FlagService flags) {
        this.flags = flags;
    }

    /** All active flags for the key's environment, e.g. {"new-checkout-flow": true}. */
    @GetMapping("/flags")
    public Map<String, Boolean> flags(@AuthenticationPrincipal ApiKeyPrincipal key) {
        return flags.snapshot(key.environmentId());
    }
}