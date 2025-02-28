package fr.ninesliced.shotcave.game;

import fr.ninesliced.shotcave.api.generation.rooms.IRoom;
import fr.ninesliced.shotcave.api.generation.rooms.RoomType;
import fr.ninesliced.shotcave.generation.Room;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.Configs;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3f;

import java.util.ArrayList;

public class Lobby {

    private final ArrayList<IRoom> rooms;
    private final Vector3f spawnOffset;

    public Lobby(ConfigurationSection section) {
        this.rooms = new ArrayList<>();

        if (section == null) {
            this.spawnOffset = new Vector3f();
            return;
        }
        this.spawnOffset = ConfigUtils.getVector3f(section.getConfigurationSection("spawn-offset"));

        if (section.contains("rooms") && section.isString("rooms")) {
            String roomGroup = section.getString("rooms");

            Configs.loadConfig("rooms/" + roomGroup, true);
            ConfigurationSection groupConfig = Configs.getConfig("rooms/" + roomGroup);
            if (groupConfig == null) return;

            ConfigurationSection roomTypeSection = groupConfig.getConfigurationSection(RoomType.LOBBY.name());
            if (roomTypeSection == null) return;

            for (String roomName : roomTypeSection.getKeys(false)) {
                ConfigurationSection roomSection = roomTypeSection.getConfigurationSection(roomName);
                if (roomSection == null) continue;
                Room room = new Room(roomSection);
                rooms.add(room);
            }
        }
    }

    public ArrayList<IRoom> getRooms() {
        return rooms;
    }

    public IRoom getRandomRoom() {
        return rooms.get((int) (Math.random() * rooms.size()));
    }

    public Vector3f getSpawnOffset() {
        return spawnOffset;
    }
}
