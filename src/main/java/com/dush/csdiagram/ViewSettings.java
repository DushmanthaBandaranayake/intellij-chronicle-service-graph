package com.dush.csdiagram;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The diagram's layout choices, kept in the IDE settings so every diagram opens the way it was last left:
 * direction {@code tb} (top to bottom) or {@code lr} (left to right), queues drawn as {@code arrows} or {@code boxes},
 * and whether arrows show their input's settings ({@code on}, the default, or {@code off}).
 * Also the services and queues hidden from each file's diagram.
 *
 * @author Dushmantha Bandaranayake
 */
final class ViewSettings {

    private static final String KEY = "chronicle.services.diagram.view";
    private static final String HIDDEN_KEY = "chronicle.services.diagram.hidden:";

    private ViewSettings() {
    }

    /**
     * The saved choice as the JSON the page reads, or "null" for the page's defaults. Saved as {@code dir,style,params};
     * a value saved before 1.0.5 has no {@code params} part, and the page then keeps its default (shown).
     */
    static @NotNull String json() {
        String saved = PropertiesComponent.getInstance().getValue(KEY);
        if (saved == null) return "null";
        String[] parts = saved.split(",");
        if (parts.length < 2 || parts.length > 3 || !validDir(parts[0]) || !validStyle(parts[1])) return "null";
        String json = "{\"dir\":\"" + parts[0] + "\",\"style\":\"" + parts[1] + "\"";
        if (parts.length == 3 && validParams(parts[2])) json += ",\"params\":" + "on".equals(parts[2]);
        return json + "}";
    }

    /** @param params {@code on} or {@code off}: whether arrows show their input's settings, such as startFromStrategy */
    static void save(@NotNull String dir, @NotNull String style, @Nullable String params) {
        if (!validDir(dir) || !validStyle(style)) return;
        PropertiesComponent.getInstance().setValue(KEY, dir + "," + style + (params != null && validParams(params) ? "," + params : ""));
    }

    /**
     * The services and queues hidden from one file's diagram, as a JSON array of ids ({@code s:name}, {@code q:name}).
     * Kept per project and per file, so they survive closing the file and restarting the IDE.
     */
    static @NotNull String hiddenJson(@NotNull Project project, @NotNull VirtualFile file) {
        String saved = PropertiesComponent.getInstance(project).getValue(hiddenKey(file));
        StringBuilder json = new StringBuilder("[");
        if (saved != null) {
            for (String id : saved.split("\n")) {
                if (!validId(id)) continue;
                if (json.length() > 1) json.append(',');
                json.append(DiagramJson.str(id));
            }
        }
        return json.append(']').toString();
    }

    static void saveHidden(@NotNull Project project, @NotNull VirtualFile file, @NotNull List<String> ids) {
        StringBuilder value = new StringBuilder();
        for (String id : ids) {
            if (!validId(id)) continue;
            if (value.length() > 0) value.append('\n');
            value.append(id);
        }
        PropertiesComponent settings = PropertiesComponent.getInstance(project);
        if (value.length() == 0) settings.unsetValue(hiddenKey(file));
        else settings.setValue(hiddenKey(file), value.toString());
    }

    private static String hiddenKey(VirtualFile file) {
        return HIDDEN_KEY + file.getUrl();
    }

    private static boolean validId(String id) {
        return id.length() > 2 && (id.startsWith("s:") || id.startsWith("q:")) && id.indexOf('\n') < 0;
    }

    private static boolean validDir(String dir) {
        return "tb".equals(dir) || "lr".equals(dir);
    }

    private static boolean validParams(String params) {
        return "on".equals(params) || "off".equals(params);
    }

    private static boolean validStyle(String style) {
        return "arrows".equals(style) || "boxes".equals(style);
    }
}
