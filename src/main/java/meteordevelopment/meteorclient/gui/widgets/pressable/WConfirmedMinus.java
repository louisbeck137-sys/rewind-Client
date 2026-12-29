/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.gui.widgets.pressable;

import net.minecraft.client.gui.Click;

public class WConfirmedMinus extends WMinus {
    protected boolean pressedOnce = false;

    @Override
    public boolean onMouseClicked(Click click, boolean doubled) {
        boolean pressed = super.onMouseClicked(click, doubled);
        if (!pressed) {
            pressedOnce = false;
        }
        return pressed;
    }

    @Override
    public boolean onMouseReleased(Click click) {
        if (!pressed || click.button() != pressedButton) return false;

        boolean releaseInside = isOver(click.x(), click.y());
        if (releaseInside && pressedOnce) super.onMouseReleased(click);
        else clearPressed();

        pressedOnce = releaseInside && !pressedOnce;
        return false;
    }
}
