package fr.ninesliced.shotcave.database;

import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.database.entity.GameStats;
import fr.ninesliced.shotcave.database.entity.PlayerStats;
import fr.ninesliced.shotcave.tool.Configs;
import org.bson.BsonDocument;
import org.bson.BsonDocumentWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;

import java.sql.SQLException;
import java.util.Collections;

import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;

public class Database {
    private static Database instance;
    private final MongoClient mongoClient;
    private final MongoDatabase database;

    private final MongoCollection<PlayerStats> playerCollection;
    private final MongoCollection<GameStats> gameCollection;
    private final CodecRegistry codecRegistry;

    public static Database getInstance() {
        if (instance == null) {
            try {
                instance = new Database(
                    Configs.getConfig("config").getConfigurationSection("database")
                );
            } catch (SQLException e) {
                Shotcave plugin = Shotcave.instance;
                plugin.getLogger().severe("Error while initializing the database:");
                plugin.getLogger().severe(e.getMessage());
                Bukkit.getPluginManager().disablePlugin(plugin);
            } catch (NullPointerException e) {
                Shotcave.instance.getLogger().severe(
                    "Database configuration section is missing in config.yml. " +
                    "Please check your configuration."
                );
                Bukkit.getPluginManager().disablePlugin(Shotcave.instance);
            } catch (Exception e) {
                Shotcave.instance.getLogger().severe("Unexpected error while initializing the database:");
                Shotcave.instance.getLogger().severe(e.getMessage());
                Bukkit.getPluginManager().disablePlugin(Shotcave.instance);
            }
        }
        return instance;
    }

    private Database(ConfigurationSection config) throws SQLException {
        String databaseName = config.getString("database", "shotcave");
        String host = config.getString("host", "localhost");
        String username = config.getString("user", "");
        String password = config.getString("pass", "");
        int port = config.getInt("port", 27017);

        // Configuration améliorée du codec POJO
        PojoCodecProvider pojoProvider = PojoCodecProvider.builder()
                .automatic(true)
                .conventions(org.bson.codecs.pojo.Conventions.DEFAULT_CONVENTIONS)
                .build();

        this.codecRegistry = fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                fromProviders(pojoProvider)
        );

        MongoClientSettings.Builder settingsBuilder = MongoClientSettings.builder()
                .applyToClusterSettings(cs ->
                        cs.hosts(Collections.singletonList(
                                new ServerAddress(host, port)
                        ))
                )
                .codecRegistry(codecRegistry);

        // Only apply credentials if both username and password are not empty
        if (username != null && !username.isEmpty() && password != null && !password.isEmpty()) {
            MongoCredential credential = MongoCredential.createCredential(
                    username,
                    databaseName,
                    password.toCharArray()
            );
            settingsBuilder.credential(credential);
        }

        MongoClientSettings settings = settingsBuilder.build();

        this.mongoClient = MongoClients.create(settings);
        this.database = mongoClient.getDatabase(databaseName)
                .withCodecRegistry(codecRegistry);

        this.playerCollection = database.getCollection("player_stats", PlayerStats.class);
        this.gameCollection = database.getCollection("game_stats", GameStats.class);
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    public MongoClient getMongoClient() {
        return mongoClient;
    }

    public void close() {
        mongoClient.close();
    }

    public MongoCollection<PlayerStats> getPlayerCollection() {
        return playerCollection;
    }

    public MongoCollection<GameStats> getGameCollection() {
        return gameCollection;
    }
    public <T> BsonDocument toBsonDocument(T entity) {
        @SuppressWarnings("unchecked")
        Codec<T> codec = (Codec<T>) codecRegistry.get(entity.getClass());
        BsonDocument doc = new BsonDocument();
        codec.encode(
                new BsonDocumentWriter(doc),
                entity,
                EncoderContext.builder()
                        .isEncodingCollectibleDocument(true)
                        .build()
        );
        return doc;
    }
}
