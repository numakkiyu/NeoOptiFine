package com.neooptifine.ui;

import com.neooptifine.i18n.NeoOptiFineLanguageKeys;

public enum ClassicMenuId {
    SHADERS("shaders", NeoOptiFineLanguageKeys.MENU_SHADERS),
    DETAILS("details", NeoOptiFineLanguageKeys.MENU_DETAILS),
    QUALITY("quality", NeoOptiFineLanguageKeys.MENU_QUALITY),
    PERFORMANCE("performance", NeoOptiFineLanguageKeys.MENU_PERFORMANCE),
    ANIMATIONS("animations", NeoOptiFineLanguageKeys.MENU_ANIMATIONS),
    OTHER("other", NeoOptiFineLanguageKeys.MENU_OTHER);

    private final String routeKey;
    private final String titleKey;

    ClassicMenuId(String routeKey, String titleKey) {
        this.routeKey = routeKey;
        this.titleKey = titleKey;
    }

    public String routeKey() {
        return routeKey;
    }

    public String titleKey() {
        return titleKey;
    }

    public static ClassicMenuId fromRouteKey(String routeKey) {
        for (ClassicMenuId menuId : values()) {
            if (menuId.routeKey.equals(routeKey)) {
                return menuId;
            }
        }

        throw new IllegalArgumentException("Unknown classic menu route: " + routeKey);
    }
}
