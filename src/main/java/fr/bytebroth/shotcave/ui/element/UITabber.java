package fr.bytebroth.shotcave.ui.element;

import fr.bytebroth.shotcave.tool.LoggerUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;

public class UITabber extends UIElement {
    private ArrayList<UIElement> tabs;
    protected int curTabIndex;

    public UITabber(UIContext context, int x, int y, int w, int h) {
        super(context, x, y, w, h);

        this.tabs = new ArrayList<>();
        this.curTabIndex = 0;
    }

    @Override
    public void init() {

    }

    @Override
    public void draw() {
        if (this.tabs.size() == 0) {
            new UIArea(getContext(), 0, 0, this.getWidth(), this.getHeight(), new ItemStack(Material.AIR)).draw();
            return;
        }

        UIElement currentTab = this.getCurrentTab();
        if (currentTab == null)
            return;

        currentTab.draw();
    }

    public void connectButton(UIButton button, UIElement tab) {
        this.connectButton(button, tab, () -> {});
    }
    public void connectButton(UIButton button, UIElement tab, Runnable postClick) {
        int tabIndex = this.tabs.size();
        button.setOnClick(() -> {
            this.setCurrentTab(tabIndex);
            postClick.run();
        });
        this.addTab(tab);
    }

    public void addTab(UIElement tab) {
        this.tabs.add(tab);
        if (this.tabs.size() == 1)
            this.setCurrentTab(0);
    }
    public void addTabs(Collection<? extends UIElement> tabColl) {
        tabColl.forEach(this::addTab);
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

    /**
     * Checks whether an index is within the bounds of the possible tab numbers (0 <= index < numberOfTabs)
     * @param index The index to check
     * @return Whether the index is within (0 <= index < numberOfTabs)
     */
    public boolean isWithinBounds(int index) {
        return 0 <= index && index < this.tabs.size();
    }

    public void setCurrentTab(int index) {
        if (!(isWithinBounds(index)))
            return;
        this.curTabIndex = index;
        this.getChildren().clear();
        this.addChild(this.getCurrentTab());

        this.getContext().draw();
    }


    public void prevTab() {
        this.setCurrentTab(this.curTabIndex - 1);
    }
    public void nextTab() {
        this.setCurrentTab(this.curTabIndex + 1);
    }

    public boolean canFlipToPrevPage() {
        return isWithinBounds(this.curTabIndex - 1);
    }
    public boolean canFlipToNextPage() {
        return isWithinBounds(this.curTabIndex + 1);
    }

    public ArrayList<UIElement> getTabs() {
        return tabs;
    }
}
