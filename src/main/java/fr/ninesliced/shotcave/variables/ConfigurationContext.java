package fr.ninesliced.shotcave.variables;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectParameter;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.object.chemistry.GameEffect;
import fr.ninesliced.shotcave.variables.types.*;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.joml.Vector2i;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.List;

public class ConfigurationContext {

    private final ConfigurationSection section;

    public ConfigurationContext(ConfigurationSection section) {
        this.section = section;
    }

    public ConfigurationContext(String path, String value) {
        this.section = new YamlConfiguration();
        this.section.set(path, value);
    }

    public boolean contains(String key) {
        return section.contains(key);
    }

    public IntResult getInt(String key) {
        return new IntResult(section, key, -1);
    }

    public IntResult getInt(String key, int defaultValue) {
        return new IntResult(section, key, defaultValue);
    }

    public DoubleResult getDouble(String key) {
        return new DoubleResult(section, key, -1);
    }

    public DoubleResult getDouble(String key, double defaultValue) {
        return new DoubleResult(section, key, defaultValue);
    }

    public FloatResult getFloat(String key) {
        return new FloatResult(section, key, -1);
    }

    public FloatResult getFloat(String key, float defaultValue) {
        return new FloatResult(section, key, defaultValue);
    }

    public StringResult getString(String key) {
        return new StringResult(section, key, "null");
    }

    public StringResult getString(String key, String defaultValue) {
        return new StringResult(section, key, defaultValue);
    }

    public BooleanResult getBoolean(String key) {
        return new BooleanResult(section, key, false);
    }

    public BooleanResult getBoolean(String key, boolean defaultValue) {
        return new BooleanResult(section, key, defaultValue);
    }

    public StringListResult getStringList(String key) {
        return new StringListResult(section, key, new ArrayList<>());
    }

    public StringListResult getStringList(String key, List<String> defaultValue) {
        return new StringListResult(section, key, defaultValue);
    }

    public MaterialResult getMaterial(String key) {
        return new MaterialResult(section, key, Material.BARRIER);
    }

    public MaterialResult getMaterial(String key, Material defaultValue) {
        return new MaterialResult(section, key, defaultValue);
    }

    public ParticleResult getParticle(String key) {
        return new ParticleResult(section, key, null);
    }

    public ParticleResult getParticle(String key, Particle defaultValue) {
        return new ParticleResult(section, key, defaultValue);
    }

    public SoundResult getSound(String key) {
        return new SoundResult(section, key, null);
    }

    public SoundResult getSound(String key, Sound defaultValue) {
        return new SoundResult(section, key, defaultValue);
    }

    public SoundCategoryResult getSoundCategory(String key) {
        return new SoundCategoryResult(section, key, null);
    }

    public SoundCategoryResult getSoundCategory(String key, SoundCategory defaultValue) {
        return new SoundCategoryResult(section, key, defaultValue);
    }

    public Vector3iResult getVector3i(String key) {
        return new Vector3iResult(section, key, new Vector3i());
    }

    public Vector3iResult getVector3i(String key, Vector3i defaultValue) {
        return new Vector3iResult(section, key, defaultValue);
    }

    public Vector3dResult getVector3d(String key) {
        return new Vector3dResult(section, key, new Vector3d());
    }

    public Vector3dResult getVector3d(String key, Vector3d defaultValue) {
        return new Vector3dResult(section, key, defaultValue);
    }

    public Vector3fResult getVector3f(String key) {
        return new Vector3fResult(section, key, new Vector3f());
    }

    public Vector3fResult getVector3f(String key, Vector3f defaultValue) {
        return new Vector3fResult(section, key, defaultValue);
    }

    public VectorResult getVector(String key) {
        return new VectorResult(section, key, new Vector());
    }

    public VectorResult getVector(String key, Vector defaultValue) {
        return new VectorResult(section, key, defaultValue);
    }

    public LocationResult getLocation(String key) {
        return new LocationResult(section, key, new Location(null, 0, 0, 0));
    }

    public LocationResult getLocation(String key, Location defaultValue) {
        return new LocationResult(section, key, defaultValue);
    }

    public WeaponResult getWeapon(String key) {
        return new WeaponResult(section, key, "null");
    }

    public WeaponResult getWeapon(String key, String defaultWeaponId) {
        return new WeaponResult(section, key, defaultWeaponId);
    }

    public GunResult getGun(String key) {
        return new GunResult(section, key, "null");
    }

    public GunResult getGun(String key, String defaultGunId) {
        return new GunResult(section, key, defaultGunId);
    }

    public MobConfigResult getMobConfig(String key) {
        return new MobConfigResult(section, key, "null");
    }

    public MobConfigResult getMobConfig(String key, String defaultEntityId) {
        return new MobConfigResult(section, key, defaultEntityId);
    }

    public ArmorResult getArmor(String key) {
        return new ArmorResult(section, key, "null");
    }

    public ArmorResult getArmor(String key, String defaultArmorId) {
        return new ArmorResult(section, key, defaultArmorId);
    }

    public DamageReasonResult getDamageReason(String key) {
        return new DamageReasonResult(section, key, DamageReason.UNKNOWN);
    }

    public DamageReasonResult getDamageReason(String key, DamageReason defaultValue) {
        return new DamageReasonResult(section, key, defaultValue);
    }

    public LootTableContainerResult getLootTableContainer(String key) {
        return new LootTableContainerResult(section, key, null);
    }

    public LootTableContainerResult getLootTableContainer(String key, String defaultLootId) {
        return new LootTableContainerResult(section, key, defaultLootId);
    }

    public GameEffectResult getGameEffect(String key) {
        return new GameEffectResult(section, key, null);
    }

    public GameEffectResult getGameEffect(String key, String defaultEffectId) {
        return new GameEffectResult(section, key, defaultEffectId);
    }

    public GameEffectListResult getGameEffectList(String key) {
        return new GameEffectListResult(section, key, new ArrayList<>());
    }

    public GameEffectListResult getGameEffectList(String key, List<IGameEffect> defaultValue) {
        return new GameEffectListResult(section, key, defaultValue);
    }

    public GameEffectParameterResult getGameEffectParameter(String key) {
        return new GameEffectParameterResult(section, key, null);
    }

    public GameEffectParameterResult getGameEffectParameter(String key, GameEffectParameter defaultValue) {
        return new GameEffectParameterResult(section, key, defaultValue);
    }

    public GameEffectParameterListResult getGameEffectParameterList(String key) {
        return new GameEffectParameterListResult(section, key, new ArrayList<>());
    }

    public GameEffectParameterListResult getGameEffectParameterList(String key, List<GameEffectParameter> defaultValue) {
        return new GameEffectParameterListResult(section, key, defaultValue);
    }

    public PotionEffectResult getPotionEffect(String key) {
        return new PotionEffectResult(section, key, null);
    }

    public PotionEffectResult getPotionEffect(String key, PotionEffect defaultValue) {
        return new PotionEffectResult(section, key, defaultValue);
    }

    public PotionEffectListResult getPotionEffectList(String key) {
        return new PotionEffectListResult(section, key, new ArrayList<>());
    }

    public PotionEffectListResult getPotionEffectList(String key, List<PotionEffect> defaultValue) {
        return new PotionEffectListResult(section, key, defaultValue);
    }

    public PotionEffectTypeResult getPotionEffectType(String key) {
        return new PotionEffectTypeResult(section, key, null);
    }

    public PotionEffectTypeResult getPotionEffectType(String key, PotionEffectType defaultValue) {
        return new PotionEffectTypeResult(section, key, defaultValue);
    }

    public PotionEffectTypeListResult getPotionEffectTypeList(String key) {
        return new PotionEffectTypeListResult(section, key, new ArrayList<>());
    }

    public PotionEffectTypeListResult getPotionEffectTypeList(String key, List<PotionEffectType> defaultValue) {
        return new PotionEffectTypeListResult(section, key, defaultValue);
    }

    public ColorResult getColor(String key) {
        return new ColorResult(section, key, Color.WHITE);
    }

    public ColorResult getColor(String key, Color defaultValue) {
        return new ColorResult(section, key, defaultValue);
    }

    public DyeColorResult getDyeColor(String key) {
        return new DyeColorResult(section, key, DyeColor.WHITE);
    }

    public DyeColorResult getDyeColor(String key, DyeColor defaultValue) {
        return new DyeColorResult(section, key, defaultValue);
    }

    public BillboardResult getBillboard(String billboard) {
        return new BillboardResult(section, billboard, Display.Billboard.CENTER);
    }

    public BillboardResult getBillboard(String billboard, Display.Billboard defaultValue) {
        return new BillboardResult(section, billboard, defaultValue);
    }

    public RangeResult getRange(String amount) {
        return new RangeResult(section, amount, new Vector2i(0, 0));
    }

    public RangeResult getRange(String amount, Vector2i defaultValue) {
        return new RangeResult(section, amount, defaultValue);
    }

    public GameEntityResult getGameEntity(String victim) {
        return new GameEntityResult(section, victim, null);
    }

    public GameEntityResult getGameEntity(String victim, IGameEntity defaultValue) {
        return new GameEntityResult(section, victim, defaultValue);
    }

    public ConfigurationSection getConfigurationSection() {
        return section;
    }

    public ConfigurationContext getConfigurationSection(String key) {
        if (!(section.contains(key) && section.isConfigurationSection(key)))
            return null;
        return new ConfigurationContext(section.getConfigurationSection(key));
    }
}
