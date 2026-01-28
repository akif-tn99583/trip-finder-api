package com.technonext.tripfinder.security.constants;


import java.util.Arrays;

public final class SecurityConstants {

    // Public method to access the private PUBLIC_URLS
    public static String[] getPublicUrls() {
        // Return a copy to prevent modification
        return PUBLIC_URLS.clone();
    }

    // Public method to check if a path is public
    public static boolean isPublicUrl(String path) {
        // Convert ant-style pattern to a simple prefix check
        for (String publicUrl : PUBLIC_URLS) {
            String prefix = publicUrl.replace("/**", "");
            if (path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    // Swagger UI endpoints
    private static final String[] SWAGGER_URLS = {
            "/api-docs/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-resources/**",
            "/webjars/**"
    };

    private static final String[] ACTUATOR_URLS = {
            "/actuator/**"
    };

    // Public API endpoints - private as requested
    private static final String[] PUBLIC_API_URLS = {
            "/api/public/**",
            "/debug/**",
    };

    // All public URLs combined - private as requested
    private static final String[] PUBLIC_URLS = combine(
            SWAGGER_URLS,
            PUBLIC_API_URLS,
            ACTUATOR_URLS
    );

    // Helper method to combine string arrays
    private static String[] combine(String[]... arrays) {
        return Arrays.stream(arrays)
                .flatMap(Arrays::stream)
                .toArray(String[]::new);
    }
}