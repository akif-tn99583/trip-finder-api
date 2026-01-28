package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public enum SocialAuthProvider {
    FACEBOOK("facebook.com"),
    GOOGLE("google.com"),
    APPLE("apple.com");

    private final String providerName;

    SocialAuthProvider(String providerName) {
        this.providerName = providerName;
    }
}
