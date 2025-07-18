package fr.ninesliced.shotcave.database.entity;

import java.util.UUID;

public class PrimitivePlayerStats {

    private String uuid;

    private int kills;
    private int bossKills;
    private int faints;
    private int deaths;
    private int revive;
    private double damageDealt;
    private double damageTaken;
    private double damageHealed;
    private int moneyEarned;
    private int moneySpent;
    private int boughtItems;
    private int lootcrateOpened;
    private int openedDoors;

    public PrimitivePlayerStats() {
        this.uuid = "";
        this.kills = 0;
        this.bossKills = 0;
        this.faints = 0;
        this.deaths = 0;
        this.revive = 0;
        this.damageDealt = 0.0;
        this.damageTaken = 0.0;
        this.damageHealed = 0.0;
        this.moneyEarned = 0;
        this.moneySpent = 0;
        this.boughtItems = 0;
        this.lootcrateOpened = 0;
        this.openedDoors = 0;
    }

    public PrimitivePlayerStats(
            String id,
            int kills,
            int bossKills,
            int faints,
            int deaths,
            int revive,
            double damageDealt,
            double damageTaken,
            double damageHealed,
            int moneyEarned,
            int moneySpent,
            int boughtItems,
            int lootcrateOpened,
            int openedDoors
    ) {
        this.uuid = id;
        this.kills = kills;
        this.bossKills = bossKills;
        this.faints = faints;
        this.deaths = deaths;
        this.revive = revive;
        this.damageDealt = damageDealt;
        this.damageTaken = damageTaken;
        this.damageHealed = damageHealed;
        this.moneyEarned = moneyEarned;
        this.moneySpent = moneySpent;
        this.boughtItems = boughtItems;
        this.lootcrateOpened = lootcrateOpened;
        this.openedDoors = openedDoors;
    }

    public PrimitivePlayerStats(UUID uuid) {
        this(
            uuid.toString(),
            0, // kills
            0, // bossKills
            0, // faints
            0, // deaths
            0, // revive
            0.0, // damageDealt
            0.0, // damageTaken
            0.0, // damageHealed
            0, // moneyEarned
            0, // moneySpent
            0, // boughtItems
            0, // lootcrateOpened
            0  // openedDoors
        );
    }

    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }

    public int getKills() { return kills; }
    public void setKills(int kills) { this.kills = kills; }

    public int getBossKills() { return bossKills; }
    public void setBossKills(int bossKills) { this.bossKills = bossKills; }

    public int getFaints() { return faints; }
    public void setFaints(int faints) { this.faints = faints; }

    public int getDeaths() { return deaths; }
    public void setDeaths(int deaths) { this.deaths = deaths; }

    public int getRevive() { return revive; }
    public void setRevive(int revive) { this.revive = revive; }

    public double getDamageDealt() { return damageDealt; }
    public void setDamageDealt(double damageDealt) { this.damageDealt = damageDealt; }

    public double getDamageTaken() { return damageTaken; }
    public void setDamageTaken(double damageTaken) { this.damageTaken = damageTaken; }

    public double getDamageHealed() { return damageHealed; }
    public void setDamageHealed(double damageHealed) { this.damageHealed = damageHealed; }

    public int getMoneyEarned() { return moneyEarned; }
    public void setMoneyEarned(int moneyEarned) { this.moneyEarned = moneyEarned; }

    public int getMoneySpent() { return moneySpent; }
    public void setMoneySpent(int moneySpent) { this.moneySpent = moneySpent; }

    public int getBoughtItems() { return boughtItems; }
    public void setBoughtItems(int boughtItems) { this.boughtItems = boughtItems; }

    public int getLootcrateOpened() { return lootcrateOpened; }
    public void setLootcrateOpened(int lootcrateOpened) { this.lootcrateOpened = lootcrateOpened; }

    public int getOpenedDoors() { return openedDoors; }
    public void setOpenedDoors(int openedDoors) { this.openedDoors = openedDoors; }

    public void incrementKills() {
        this.kills++;
    }

    public void incrementBossKills() {
        this.bossKills++;
    }

    public void incrementFaints() {
        this.faints++;
    }

    public void incrementDeaths() {
        this.deaths++;
    }

    public void incrementRevives() {
        this.revive++;
    }

    public void incrementDamageDealt(double amount) {
        this.damageDealt += amount;
    }

    public void incrementDamageTaken(double amount) {
        this.damageTaken += amount;
    }

    public void incrementDamageHealed(double amount) {
        this.damageHealed += amount;
    }

    public void incrementMoneyEarned(int amount) {
        this.moneyEarned += amount;
    }

    public void incrementMoneySpent(int amount) {
        this.moneySpent += amount;
    }

    public void incrementBoughtItems() {
        this.boughtItems++;
    }

    public void incrementLootcrateOpened() {
        this.lootcrateOpened++;
    }

    public void incrementOpenedDoors() {
        this.openedDoors++;
    }
}
