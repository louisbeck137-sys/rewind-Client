/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.gui.screens;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.tabs.TabScreen;
import meteordevelopment.meteorclient.gui.tabs.Tabs;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.input.WTextBox;
import meteordevelopment.meteorclient.systems.config.Config;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.misc.NbtUtils;
import meteordevelopment.meteorclient.utils.misc.input.Input;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.apache.commons.lang3.SystemUtils;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static com.mojang.blaze3d.platform.InputConstants.*;
import static meteordevelopment.meteorclient.MeteorClient.mc;
import static meteordevelopment.meteorclient.utils.Utils.getWindowHeight;
import static meteordevelopment.meteorclient.utils.Utils.getWindowWidth;

public class ModulesScreen extends TabScreen {
    private WRewindInterface interfaceWidget;

    public ModulesScreen(GuiTheme theme) {
        super(theme, Tabs.get().getFirst());
    }

    @Override
    public void initWidgets() {
        interfaceWidget = new WRewindInterface();
        add(interfaceWidget);
    }

    @Override
    public boolean toClipboard() {
        return NbtUtils.toClipboard(Modules.get());
    }

    @Override
    public boolean fromClipboard() {
        boolean restored = NbtUtils.fromClipboard(Modules.get());
        if (restored) reload();
        return restored;
    }

    @Override
    public void reload() {
        if (interfaceWidget != null) interfaceWidget.refreshModules();
    }

    private static class WRewindInterface extends WWidget {
        private static final int NAV_NONE = -1;
        private static final int NAV_ALL = -2;
        private static final int NAV_FAVORITES = -3;

        private static final Color DIM = new Color(0, 0, 0, 175);
        private static final Color PANEL = new Color(8, 8, 10, 250);
        private static final Color SIDEBAR = new Color(14, 14, 17, 255);
        private static final Color BORDER = new Color(42, 42, 48, 255);
        private static final Color ROW = new Color(19, 19, 23, 255);
        private static final Color ROW_HOVER = new Color(30, 30, 36, 255);
        private static final Color ROW_ACTIVE = new Color(31, 25, 40, 255);
        private static final Color SELECTED = new Color(36, 29, 47, 255);
        private static final Color WHITE = new Color(245, 245, 248, 255);
        private static final Color MUTED = new Color(155, 155, 165, 255);
        private static final Color ACCENT = new Color(174, 116, 255, 255);
        private static final Color ENABLED = new Color(190, 145, 255, 255);
        private static final Color DISABLED = new Color(105, 105, 115, 255);

        private final List<Category> categories = new ArrayList<>();
        private final List<Module> visibleModules = new ArrayList<>();

        private Category selectedCategory;
        private boolean showingFavorites;
        private WTextBox searchBox;

        private Module pressedModule;
        private int pressedNavigation = NAV_NONE;
        private int pressedButton = -1;

        private double panelX;
        private double panelY;
        private double panelWidth;
        private double panelHeight;
        private double sidebarWidth;
        private double contentX;
        private double contentWidth;
        private double searchY;
        private double listY;
        private double listBottom;
        private double rowHeight;
        private double scroll;

        private double mouseX;
        private double mouseY;

        @Override
        public void init() {
            searchBox = theme.textBox("", "Search modules or settings...");
            searchBox.parent = this;
            searchBox.theme = theme;
            searchBox.init();
            searchBox.action = () -> {
                scroll = 0;
                refreshModules();
                invalidate();
            };

            for (Category category : Modules.loopCategories()) {
                boolean hasVisibleModules = Modules.get().getGroup(category).stream()
                    .anyMatch(module -> !Config.get().hiddenModules.get().contains(module));

                if (hasVisibleModules) categories.add(category);
            }

            selectedCategory = null;
            showingFavorites = false;
            refreshModules();
        }

        private void refreshModules() {
            visibleModules.clear();

            String query = searchBox == null ? "" : searchBox.get().trim().toLowerCase(Locale.ROOT);
            List<Module> source = new ArrayList<>();

            if (query.isEmpty()) {
                if (showingFavorites) {
                    for (Module module : Modules.get().getAll()) {
                        if (module.favorite) source.add(module);
                    }
                } else if (selectedCategory == null) {
                    source.addAll(Modules.get().getAll());
                } else {
                    source.addAll(Modules.get().getGroup(selectedCategory));
                }
            } else {
                for (Module module : Modules.get().getAll()) {
                    String title = module.title == null ? "" : module.title.toLowerCase(Locale.ROOT);
                    String description = module.description == null ? "" : module.description.toLowerCase(Locale.ROOT);

                    if (title.contains(query) || description.contains(query)) source.add(module);
                }

                Set<Module> settingMatches = Modules.get().searchSettingTitles(query);
                int settingLimit = Math.max(1, Config.get().moduleSearchCount.get());
                int settingCount = 0;

                for (Module module : settingMatches) {
                    if (settingCount >= settingLimit) break;
                    if (!source.contains(module)) {
                        source.add(module);
                        settingCount++;
                    }
                }
            }

            source.removeIf(module -> Config.get().hiddenModules.get().contains(module));
            source.sort(Comparator.comparing(module -> module.title, String.CASE_INSENSITIVE_ORDER));
            visibleModules.addAll(source);
            clampScroll();
        }

        @Override
        protected void onCalculateSize() {
            width = getWindowWidth();
            height = getWindowHeight();

            if (searchBox != null) searchBox.calculateSize();
        }

        @Override
        protected void onCalculateWidgetPositions() {
            double margin = theme.scale(12);

            panelWidth = Math.max(0, Math.min(width - margin * 2, Math.max(theme.scale(560), width * 0.84)));
            panelHeight = Math.max(0, Math.min(height - margin * 2, Math.max(theme.scale(350), height * 0.84)));
            panelX = (width - panelWidth) / 2;
            panelY = (height - panelHeight) / 2;

            sidebarWidth = Math.min(theme.scale(156), panelWidth * 0.28);
            contentX = panelX + sidebarWidth + theme.scale(20);
            contentWidth = Math.max(0, panelX + panelWidth - contentX - theme.scale(20));

            searchY = panelY + theme.scale(91);
            listY = searchY + searchBox.height + theme.scale(12);
            listBottom = panelY + panelHeight - theme.scale(35);
            rowHeight = Math.max(1, theme.scale(32));

            searchBox.x = contentX;
            searchBox.y = searchY;
            searchBox.width = contentWidth;
            searchBox.calculateWidgetPositions();

            clampScroll();
        }

        private double navigationStartY() {
            return panelY + theme.scale(91);
        }

        private double categoryStartY() {
            return navigationStartY() + 2 * (categoryHeight() + categoryGap());
        }

        private double categoryHeight() {
            return theme.scale(29);
        }

        private double categoryGap() {
            return theme.scale(5);
        }

        private double navigationX() {
            return panelX + theme.scale(12);
        }

        private double navigationWidth() {
            return sidebarWidth - theme.scale(24);
        }

        private double listHeight() {
            return Math.max(0, listBottom - listY);
        }

        private double maxScroll() {
            return Math.max(0, visibleModules.size() * rowHeight - listHeight());
        }

        private void clampScroll() {
            scroll = Math.clamp(scroll, 0, maxScroll());
        }

        private int navigationAt(double x, double y) {
            double navX = navigationX();
            double navWidth = navigationWidth();
            double navHeight = categoryHeight();
            double gap = categoryGap();

            if (x < navX || x > navX + navWidth) return NAV_NONE;

            double allY = navigationStartY();
            if (y >= allY && y <= allY + navHeight) return NAV_ALL;

            double favoritesY = allY + navHeight + gap;
            if (y >= favoritesY && y <= favoritesY + navHeight) return NAV_FAVORITES;

            for (int i = 0; i < categories.size(); i++) {
                double categoryY = categoryStartY() + i * (navHeight + gap);
                if (y >= categoryY && y <= categoryY + navHeight) return i;
            }

            return NAV_NONE;
        }

        private void selectNavigation(int navigation) {
            if (navigation == NAV_ALL) {
                selectedCategory = null;
                showingFavorites = false;
            } else if (navigation == NAV_FAVORITES) {
                selectedCategory = null;
                showingFavorites = true;
            } else if (navigation >= 0 && navigation < categories.size()) {
                selectedCategory = categories.get(navigation);
                showingFavorites = false;
            } else {
                return;
            }

            searchBox.set("");
            scroll = 0;
            refreshModules();
            invalidate();
        }

        private Module moduleAt(double x, double y) {
            if (rowHeight <= 0 || x < contentX || x > contentX + contentWidth || y < listY || y > listBottom) {
                return null;
            }

            double offset = y - listY + scroll;
            if (offset < 0) return null;

            int index = (int) (offset / rowHeight);
            if (index < 0 || index >= visibleModules.size()) return null;

            double rowY = listY + index * rowHeight - scroll;
            if (y < rowY || y > rowY + rowHeight - theme.scale(3)) return null;

            return visibleModules.get(index);
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            renderer.quad(0, 0, width, height, DIM);
            renderer.quad(panelX, panelY, panelWidth, panelHeight, PANEL);
            renderer.quad(panelX, panelY, panelWidth, theme.scale(2), ACCENT);
            renderer.quad(panelX, panelY, sidebarWidth, panelHeight, SIDEBAR);
            renderer.quad(panelX + sidebarWidth, panelY + theme.scale(48), theme.scale(1), panelHeight - theme.scale(48), BORDER);
            renderer.quad(panelX, panelY + panelHeight - theme.scale(1), panelWidth, theme.scale(1), BORDER);

            renderer.text("REWIND", panelX + theme.scale(20), panelY + theme.scale(15), WHITE, true);
            renderer.text("INTERFACE", panelX + theme.scale(105), panelY + theme.scale(17), ACCENT, false);
            renderer.text("ESC  CLOSE", panelX + panelWidth - theme.scale(88), panelY + theme.scale(19), MUTED, false);

            renderer.text("CATEGORIES", panelX + theme.scale(18), panelY + theme.scale(66), MUTED, false);

            int selectedNavigation = showingFavorites ? NAV_FAVORITES : selectedCategory == null ? NAV_ALL : categories.indexOf(selectedCategory);
            String[] navigationNames = { "All modules", "Favorites" };

            for (int i = 0; i < navigationNames.length; i++) {
                double x = navigationX();
                double y = navigationStartY() + i * (categoryHeight() + categoryGap());
                double w = navigationWidth();
                boolean selected = (i == 0 && selectedNavigation == NAV_ALL)
                    || (i == 1 && selectedNavigation == NAV_FAVORITES);
                boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + categoryHeight();

                if (selected) {
                    renderer.quad(x, y, w, categoryHeight(), SELECTED);
                    renderer.quad(x, y + theme.scale(4), theme.scale(3), categoryHeight() - theme.scale(8), ACCENT);
                } else if (hovered) {
                    renderer.quad(x, y, w, categoryHeight(), ROW_HOVER);
                }

                renderer.text(navigationNames[i], x + theme.scale(12), y + theme.scale(8), selected ? WHITE : MUTED, false);
            }

            for (int i = 0; i < categories.size(); i++) {
                Category category = categories.get(i);
                double x = navigationX();
                double y = categoryStartY() + i * (categoryHeight() + categoryGap());
                double w = navigationWidth();
                boolean selected = category.equals(selectedCategory) && !showingFavorites;
                boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + categoryHeight();

                if (selected) {
                    renderer.quad(x, y, w, categoryHeight(), SELECTED);
                    renderer.quad(x, y + theme.scale(4), theme.scale(3), categoryHeight() - theme.scale(8), ACCENT);
                } else if (hovered) {
                    renderer.quad(x, y, w, categoryHeight(), ROW_HOVER);
                }

                renderer.text(category.name, x + theme.scale(12), y + theme.scale(8), selected ? WHITE : MUTED, false);
            }

            String heading;
            if (!searchBox.get().trim().isEmpty()) heading = "Search results";
            else if (showingFavorites) heading = "Favorites";
            else heading = selectedCategory == null ? "All modules" : selectedCategory.name;

            renderer.text(heading, contentX, panelY + theme.scale(61), WHITE, true);

            int activeCount = 0;
            for (Module module : visibleModules) {
                if (module.isActive()) activeCount++;
            }

            renderer.text(visibleModules.size() + " modules  /  " + activeCount + " enabled",
                contentX + contentWidth - theme.scale(142), panelY + theme.scale(66), MUTED, false);

            searchBox.render(renderer, mouseX, mouseY, delta);

            renderer.scissorStart(contentX, listY, contentWidth, listHeight());

            for (int i = 0; i < visibleModules.size(); i++) {
                Module module = visibleModules.get(i);
                double y = listY + i * rowHeight - scroll;

                if (y + rowHeight < listY || y > listBottom) continue;

                boolean hovered = mouseX >= contentX && mouseX <= contentX + contentWidth
                    && mouseY >= Math.max(y, listY) && mouseY <= Math.min(y + rowHeight - theme.scale(3), listBottom);
                boolean active = module.isActive();

                Color background = active ? ROW_ACTIVE : hovered ? ROW_HOVER : ROW;
                renderer.quad(contentX, y, contentWidth, rowHeight - theme.scale(3), background);
                renderer.quad(contentX + theme.scale(10), y + theme.scale(9), theme.scale(3),
                    rowHeight - theme.scale(21), active ? ENABLED : DISABLED);

                renderer.text(module.title, contentX + theme.scale(22), y + theme.scale(9), WHITE, false);

                String state = active ? "ON" : "OFF";
                double stateWidth = theme.textWidth(state);
                renderer.text(state, contentX + contentWidth - stateWidth - theme.scale(14),
                    y + theme.scale(9), active ? ENABLED : MUTED, false);
            }

            renderer.scissorEnd();

            if (visibleModules.isEmpty()) {
                renderer.text(showingFavorites && searchBox.get().trim().isEmpty()
                        ? "No favorite modules yet."
                        : "No modules found.",
                    contentX + theme.scale(4), listY + theme.scale(8), MUTED, false);
            }

            renderer.text("LEFT CLICK  Toggle     RIGHT CLICK  Settings",
                panelX + theme.scale(18), panelY + panelHeight - theme.scale(21), MUTED, false);
        }

        @Override
        public boolean onMouseClicked(MouseButtonEvent click, boolean doubled) {
            double x = click.x();
            double y = click.y();

            pressedModule = null;
            pressedNavigation = NAV_NONE;
            pressedButton = -1;

            if (x >= searchBox.x && x <= searchBox.x + searchBox.width
                && y >= searchBox.y && y <= searchBox.y + searchBox.height) {
                return searchBox.mouseClicked(click, doubled);
            }

            if (searchBox.isFocused()) searchBox.setFocused(false);

            if (click.button() != MOUSE_BUTTON_LEFT && click.button() != MOUSE_BUTTON_RIGHT) return false;

            if (click.button() == MOUSE_BUTTON_LEFT) {
                int navigation = navigationAt(x, y);
                if (navigation != NAV_NONE) {
                    pressedNavigation = navigation;
                    pressedButton = click.button();
                    return true;
                }
            }

            Module module = moduleAt(x, y);
            if (module != null) {
                pressedModule = module;
                pressedButton = click.button();
                return true;
            }

            return false;
        }

        @Override
        public boolean onMouseReleased(MouseButtonEvent click) {
            boolean searchReleased = searchBox.mouseReleased(click);

            if (click.button() != pressedButton) return searchReleased;

            boolean captured = pressedModule != null || pressedNavigation != NAV_NONE;
            boolean handled = searchReleased;

            if (pressedModule != null) {
                Module releasedModule = moduleAt(click.x(), click.y());

                if (releasedModule == pressedModule) {
                    if (click.button() == MOUSE_BUTTON_LEFT) {
                        pressedModule.toggle();
                    } else if (click.button() == MOUSE_BUTTON_RIGHT) {
                        mc.gui.setScreen(theme.moduleScreen(pressedModule));
                    }
                }
            } else if (pressedNavigation != NAV_NONE && click.button() == MOUSE_BUTTON_LEFT) {
                if (navigationAt(click.x(), click.y()) == pressedNavigation) {
                    selectNavigation(pressedNavigation);
                }
            }

            pressedModule = null;
            pressedNavigation = NAV_NONE;
            pressedButton = -1;

            return handled || captured;
        }

        @Override
        public void onMouseMoved(double mouseX, double mouseY, double lastMouseX, double lastMouseY) {
            this.mouseX = mouseX;
            this.mouseY = mouseY;
            searchBox.mouseMoved(mouseX, mouseY, lastMouseX, lastMouseY);
        }

        @Override
        public boolean onMouseScrolled(double amount) {
            if (mouseX < contentX || mouseX > contentX + contentWidth || mouseY < listY || mouseY > listBottom) {
                return false;
            }

            double previous = scroll;
            scroll = Math.clamp(scroll - amount * theme.scale(36), 0, maxScroll());
            return previous != scroll;
        }

        @Override
        public boolean onKeyPressed(@NonNull KeyEvent input) {
            boolean ctrl = SystemUtils.IS_OS_MAC
                ? Input.modsMatch(input.modifiers(), MOD_SUPER)
                : Input.modsMatch(input.modifiers(), MOD_CONTROL);

            if (ctrl && input.key() == KEY_F) {
                searchBox.setFocused(true);
                searchBox.setCursorMax();
                return true;
            }

            return searchBox.keyPressed(input);
        }

        @Override
        public boolean onKeyRepeated(KeyEvent input) {
            return searchBox.keyRepeated(input);
        }

        @Override
        public boolean onCharTyped(CharacterEvent input) {
            return searchBox.charTyped(input);
        }
    }
}
