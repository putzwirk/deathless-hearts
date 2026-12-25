package com.putzwirk.deathless_hearts.platform;

import com.putzwirk.deathless_hearts.Constants;
import com.putzwirk.deathless_hearts.platform.services.IPlatformHelper;

import java.util.ServiceLoader;

public final class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    private Services() {
    }

    private static <T> T load(Class<T> serviceType) {
        T service = ServiceLoader.load(serviceType)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Failed to load service for " + serviceType.getName()));
        Constants.LOG.debug("Loaded {} for service {}", service, serviceType);
        return service;
    }
}
