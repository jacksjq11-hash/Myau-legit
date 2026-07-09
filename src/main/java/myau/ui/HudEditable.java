package myau.ui;

import myau.property.properties.FloatProperty;
import myau.property.properties.IntProperty;
import myau.property.properties.ModeProperty;

public interface HudEditable {
    float getHudEditorWidth();

    float getHudEditorHeight();

    FloatProperty getHudEditorScale();

    ModeProperty getHudEditorPositionX();

    ModeProperty getHudEditorPositionY();

    IntProperty getHudEditorOffsetX();

    IntProperty getHudEditorOffsetY();

    void renderHudEditorPreview();
}
