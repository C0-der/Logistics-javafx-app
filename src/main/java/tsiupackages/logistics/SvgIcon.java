package tsiupackages.logistics;

import javafx.scene.shape.SVGPath;

import java.util.Map;

public final class SvgIcon extends SVGPath {
    private static final Map<String, String> PATHS = Map.ofEntries(
            Map.entry("dashboard", "M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z"),
            Map.entry("fleet", "M20 8h-3V4H3c-1.1 0-2 .9-2 2v11h2a3 3 0 0 0 6 0h6a3 3 0 0 0 6 0h2v-5l-3-4zm-14 11.5A1.5 1.5 0 1 1 6 16.5a1.5 1.5 0 0 1 0 3zm11 0a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3zM17 9.5h2.5l1.5 2.5h-4V9.5z"),
            Map.entry("drivers", "M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"),
            Map.entry("deliveries", "M21 8a1 1 0 0 0-.5-.87l-8-4.5a1 1 0 0 0-.98 0l-8 4.5A1 1 0 0 0 3 8v8a1 1 0 0 0 .52.88l8 4.5a1 1 0 0 0 .96 0l8-4.5A1 1 0 0 0 21 16V8zm-9-3.35L17.96 8 12 11.35 6.04 8 12 4.65zM5 9.7l6 3.38v5.5l-6-3.38V9.7zm8 8.88v-5.5l6-3.38v5.5l-6 3.38z"),
            Map.entry("reports", "M5 9h3v10H5zm5.5-5h3v15h-3zM16 12h3v7h-3z"),
            Map.entry("depot", "M3 10.5 12 3l9 7.5V21h-6v-7H9v7H3z"),
            Map.entry("add", "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6z"),
            Map.entry("edit", "M3 17.25V21h3.75L17.8 9.95l-3.75-3.75L3 17.25zM20.7 7.05a1 1 0 0 0 0-1.4l-2.35-2.35a1 1 0 0 0-1.4 0l-1.83 1.83 3.75 3.75 1.83-1.83z"),
            Map.entry("delete", "M6 19a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14z"),
            Map.entry("refresh", "M17.65 6.35A7.95 7.95 0 0 0 12 4a8 8 0 1 0 7.93 9h-2.02A6 6 0 1 1 12 6c1.66 0 3.14.69 4.22 1.78L13 11h7V4z"),
            Map.entry("assignment", "M7 7h11l-3-3 1.4-1.4L22 8l-5.6 5.4L15 12l3-3H7zm10 10H6l3 3-1.4 1.4L2 16l5.6-5.4L9 12l-3 3h11z"),
            Map.entry("maintenance", "M22.7 19 13.6 9.9c.9-2.3.4-5-1.4-6.8-1.9-1.9-4.8-2.3-7.1-1.2l4.1 4.1-2.8 2.8-4.1-4.1c-1.1 2.3-.7 5.2 1.2 7.1 1.8 1.8 4.5 2.3 6.8 1.4l9.1 9.1c.4.4 1 .4 1.4 0l2-2c.4-.3.4-1 0-1.3z"),
            Map.entry("sign-in", "M10 17v-3H3v-4h7V7l5 5-5 5zm9-13H5a2 2 0 0 0-2 2v3h2V6h14v12H5v-3H3v3a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2z"),
            Map.entry("sign-out", "M10 17v-3H3v-4h7V7l5 5-5 5zm7-13h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3v-2h3V6h-3z"),
            Map.entry("close", "M19 6.41 17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"),
            Map.entry("search", "M15.5 14h-.79l-.28-.27a6.5 6.5 0 1 0-.71.71l.27.28v.78l5 4.99L20.49 19l-4.99-5zm-5 0A4.5 4.5 0 1 1 10.5 5a4.5 4.5 0 0 1 0 9z")
    );

    private String icon;

    public SvgIcon() {
        getStyleClass().add("app-icon");
        setMouseTransparent(true);
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        String path = PATHS.get(icon);
        if (path == null) {
            throw new IllegalArgumentException("Unknown SVG icon: " + icon);
        }
        this.icon = icon;
        setContent(path);
    }
}
