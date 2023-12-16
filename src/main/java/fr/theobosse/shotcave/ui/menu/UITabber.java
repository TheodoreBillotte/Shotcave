package fr.theobosse.shotcave.ui.menu;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;

public class UITabber extends UIElement {
    private ArrayList<UIElement> tabs;
    private HashMap<Integer, UIButton> buttons;
    private int curTabIndex;

    public UITabber(int x, int y, int w, int h, ArrayList<UIElement> tabs) {
        super(x, y, w, h);

        this.tabs = tabs;
        this.curTabIndex = 0;
        this.buttons = new HashMap<>();
        if (this.tabs.size() > 0) {
            this.addChild(this.tabs.get(0));
        }
    }

    @Override
    public void init() {

    }

    @Override
    public void draw() {
        if (this.tabs.size() == 0)
            return;

        UIElement currentTab = this.getCurrentTab();
        if (currentTab == null)
            return;

        currentTab.draw();
    }

    public void connectButton(UIButton button, int tabIndex) {
        button.setOnClick(() -> {
            this.changeCurrentTab(tabIndex);
        });
        this.buttons.put(tabIndex, button);
    }

    @Nullable
    public UIElement getCurrentTab() {
        if (this.tabs.size() == 0)
            return null;
        return this.tabs.get(this.curTabIndex);
    }

    public int getCurrentTabIndex() {
        return curTabIndex;
    }

    public void changeCurrentTab(int index) {
        this.curTabIndex = index;
        this.getChildren().clear();
        this.addChild(this.getCurrentTab());

        this.getContext().draw();
    }
}
