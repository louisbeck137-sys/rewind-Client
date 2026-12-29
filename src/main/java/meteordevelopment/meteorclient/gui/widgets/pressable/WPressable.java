/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.gui.widgets.pressable;

import meteordevelopment.meteorclient.gui.widgets.WWidget;
import net.minecraft.client.gui.Click;

import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT;

public abstract class WPressable extends WWidget {
    public Runnable action;

    protected boolean pressed;
    protected int pressedButton = -1;

    @Override
    public boolean hasPressedWidget() {
        return pressed;
    }

    protected void clearPressed() {
        pressed = false;
        pressedButton = -1;
    }

    @Override
    public boolean onMouseClicked(Click click, boolean doubled) {
        int button = click.button();

        if (!pressed && mouseOver && (button == GLFW_MOUSE_BUTTON_LEFT || button == GLFW_MOUSE_BUTTON_RIGHT)) {
            pressed = true;
            pressedButton = button;
            return true;
        }

        return false;
    }

    @Override
    public boolean onMouseReleased(Click click) {
        if (!pressed || click.button() != pressedButton) return false;

        boolean releaseInside = isOver(click.x(), click.y());
        int button = pressedButton;
        clearPressed();

        if (releaseInside) {
            onPressed(button);
            if (action != null) action.run();
        }

        return false;
    }

    protected void onPressed(int button) {}
}
