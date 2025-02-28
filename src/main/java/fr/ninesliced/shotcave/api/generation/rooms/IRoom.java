package fr.ninesliced.shotcave.api.generation.rooms;

import org.joml.Vector3f;
import org.joml.Vector3i;

import java.util.HashMap;

public interface IRoom {

    String getName();
    RoomType getType();
    int getWeight();
    Vector3f getSize();

    HashMap<Vector3i, RoomBlockData> getBlocks();

}
