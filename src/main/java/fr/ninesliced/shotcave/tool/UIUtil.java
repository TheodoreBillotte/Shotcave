package fr.ninesliced.shotcave.tool;

import org.bukkit.event.inventory.InventoryAction;
import org.joml.Vector2i;

public class UIUtil {
    /*
    NOTHING,
    PICKUP_ALL,
    PICKUP_SOME,
    PICKUP_HALF,
    PICKUP_ONE,
    PLACE_ALL,
    PLACE_SOME,
    PLACE_ONE,
    SWAP_WITH_CURSOR,
    DROP_ALL_CURSOR,
    DROP_ONE_CURSOR,
    DROP_ALL_SLOT,
    DROP_ONE_SLOT,
    MOVE_TO_OTHER_INVENTORY,
    HOTBAR_MOVE_AND_READD,
    HOTBAR_SWAP,
    CLONE_STACK,
    COLLECT_TO_CURSOR,
    UNKNOWN,
     */
    public enum SimpleInvAction {
        NOTHING,
        PICKUP,
        PLACE,
        SWAP_WITH_CURSOR,
        DROP,
        MOVE_TO_OTHER_INVENTORY,
        HOTBAR,
        CLONE_STACK,
        COLLECT_TO_CURSOR,
        UNKNOWN
    };

    public static boolean isDropAction(InventoryAction action) {
        return switch (action) {
            case DROP_ALL_CURSOR, DROP_ONE_CURSOR, DROP_ALL_SLOT, DROP_ONE_SLOT -> true;
            default -> false;
        };
    }
    public static boolean isHotbarAction(InventoryAction action) {
        return switch (action) {
            case HOTBAR_SWAP, HOTBAR_MOVE_AND_READD -> true;
            default -> false;
        };
    }
    public static boolean isPlaceAction(InventoryAction action) {
        return switch (action) {
            case PLACE_ALL, PLACE_SOME, PLACE_ONE -> true;
            default -> false;
        };
    }

    public static boolean isPickupAction(InventoryAction action) {
        return switch (action) {
            case PICKUP_ALL, PICKUP_SOME, PICKUP_HALF, PICKUP_ONE -> true;
            default -> false;
        };
    }

    /**
     * Converts an inventory slot index into an inventory position, starting from the top left. This function
     * supposes that the inventory is similar to the one of a chest (the grid is a rectangle of width 9).<br>
     * Examples: 2 -> (2, 0); 9 -> (0, 1); 20 -> (2, 2)
     * @param slot The slot number
     * @return The corresponding position in the inventory
     */
    public static Vector2i slotToPosition(int slot) {
        return new Vector2i(slot % 9, slot / 9);
    }

    public static Vector2i slotToPosition(int slot, int w) {
        return new Vector2i(slot % w, slot / w);
    }

    /**
     * Converts an inventory position into an inventory slot index, starting from the top left. This function
     * supposes that the inventory is similar to the one of a chest (the grid is a rectangle of width 9).<br>
     * For example, (2, 0) -> 2; (0, 1) -> 9; (2, 2) -> 20
     * @param position The position in the inventory
     * @return The corresponding slot number
     */
    public static int positionToSlot(Vector2i position) {
        return position.y() * 9 + position.x();
    }
}
