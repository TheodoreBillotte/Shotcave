package fr.ninesliced.shotcave.ui.element;

import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.Recti;
import fr.ninesliced.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.Stack;

public class UIContext {
    private static long nextId = 0;

    private final Player player;
    private final Inventory inventory;
    private ArrayList<UIElement> elements;
    private Recti bounds;


    public UIContext(Player player, int numberLines, String title) {
        this.player = player;
        this.inventory = Bukkit.createInventory(player, numberLines * 9, title);
        this.elements = new ArrayList<>();
        this.bounds = new Recti(0, 0, 9, numberLines);

        // Add body
        this.addElement(new UIDiv(this, 0, 0, 9, numberLines));
    }

    public Inventory getInventory() {
        return inventory;
    }
    public void openInventory(Player player) {
        UIManager.newContext(this);
        player.openInventory(this.getInventory());
    }
    public void closeInventory(Player player) {
        player.closeInventory();
    }


    public void newElement(UIElement element) {
        elements.add(element);
    }
    public ArrayList<UIElement> getElements() {
        return elements;
    }
    public UIElement getElement(long id) {
        Stack<UIElement> stack = new Stack<>();
        for (UIElement element : elements) {
            if (element.getId() == id) {
                return element;
            }
            stack.push(element);
        }

        while (!stack.isEmpty()) {
            UIElement element = stack.pop();
            if (element.getId() == id) {
                return element;
            }
            for (UIElement child : element.getChildren()) {
                stack.push(child);
            }
        }
        return null;
    }
    public UIElement getBody() {
        return elements.getFirst();
    }

    public <T extends UIElement> T addElement(T element) {
        element.init();

        this.elements.add(element);

        return element;
    }
    public void removeElement(int id) {
        this.elements.remove(id);
    }
    public void removeElement(UIElement element) {
        this.elements.remove(element);
    }

    public void onClick(ItemStack clickedItem, Vector2i position) {
        DataContainer data = new DataContainer(clickedItem);
        if (!data.containsLong("ui-id")) {
            return;
        }

        long id = data.getLong("ui-id", -1);
        if (id == -1) {
            return;
        }

        UIElement element = getElement(id);
        if (!(element instanceof UIButton button)) {
            return;
        }

        button.onClick();
    }

    private void drawRecursive(UIElement element) {
        element.preDraw();
        element.draw();

        for (UIElement child: element.getChildren()) {
            drawRecursive(child);
        }
    }
    public void draw() {
        drawRecursive(this.getBody());
    }

    public Player getPlayer() {
        return player;
    }
}
