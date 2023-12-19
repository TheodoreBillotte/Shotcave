package fr.theobosse.shotcave.ui.menu;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicReference;

public class UIAnimatedTabber extends UITabber {
    private UIArea bigTab;
    public UIAnimatedTabber(UIContext context, int x, int y, int w, int h) {
        super(context, x, y, w, h);
    }

    @Override
    public void init() {}
    public void initTabs() {
        this.bigTab = new UIArea(getContext(), 0, 0, this.getTabs().size() * getWidth(), getHeight(), new ItemStack(Material.WHITE_STAINED_GLASS_PANE));
        for (int i = 0; i < this.getTabs().size(); i++) {
            UIElement tab = this.getTabs().get(i);
            this.bigTab.addChild(tab);
            tab.setPosition(new Vector2i(i * getWidth(), 0));
        }

        this.addChild(this.bigTab);
    }

    @Override
    public void draw() {
        this.bigTab.draw();
    }

    public void connectButton(UIButton button, UIElement tab) {
        this.connectButton(button, tab, () -> {});
    }
    public void connectButton(UIButton button, UIElement tab, Runnable postClick) {
        int tabIndex = this.getTabs().size();
        button.setOnClick(() -> {
            this.setCurrentTab(tabIndex);
            postClick.run();
        });
        this.addTab(tab);
    }

    public void setCurrentTab(int index) {
        if (!(0 <= index && index < this.getTabs().size()))
            return;

        int iterations = 9;
        UIAnimatedTabber tabber = this;
        int oldIndex = getCurrentTabIndex();
        BukkitRunnable runnable = new BukkitRunnable() {
            double r = 0.0;
            @Override
            public void run() {
                if (r > 1) {
                    tabber.bigTab.setPosition(new Vector2i(-index * tabber.getWidth(), 0));
                    tabber.getContext().draw();
                    this.cancel();
                    return;
                }
                if (tabber.bigTab != null) {
                    tabber.bigTab.setPosition(new Vector2i(
                        (int) GameUtil.lerp(-oldIndex * tabber.getWidth(), -index * tabber.getWidth(), r), 0
                    ));
                }
                r += 1 / (double) iterations;
                tabber.getContext().draw();
            }
        };
        runnable.runTaskTimer(Shotcave.instance, 0, 1);
        this.curTabIndex = index;

        this.getContext().draw();
    }
}
