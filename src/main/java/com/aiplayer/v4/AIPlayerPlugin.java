package com.aiplayer.v4;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class AIPlayerPlugin extends JavaPlugin {
    private NamespacedKey npcKey;
    private NamespacedKey kingdomKey;
    private final List<UUID> managedNpcs = new ArrayList<>();

    @Override
    public void onEnable() {
        npcKey = new NamespacedKey(this, "aiplayer_npc");
        kingdomKey = new NamespacedKey(this, "aiplayer_kingdom");
        saveDefaultConfig();
        loadNpcIds();
        getLogger().info("AIPlayer V4 foundation enabled. Saved NPC IDs: " + managedNpcs.size());
    }

    @Override
    public void onDisable() {
        saveNpcIds();
    }

    private void loadNpcIds() {
        managedNpcs.clear();
        for (String raw : getConfig().getStringList("npcs")) {
            try {
                managedNpcs.add(UUID.fromString(raw));
            } catch (IllegalArgumentException ex) {
                getLogger().warning("Ignoring invalid saved NPC UUID: " + raw);
            }
        }
    }

    private void saveNpcIds() {
        getConfig().set("npcs", managedNpcs.stream().map(UUID::toString).toList());
        saveConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("aiplayer")) return false;
        if (!sender.hasPermission("aiplayer.admin")) {
            sender.sendMessage("§cYou do not have permission.");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage("§eAIPlayer: §f/aiplayer create <kingdom name> [1-12] | status | remove");
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "create" -> createKingdom(sender, args);
            case "status" -> showStatus(sender);
            case "remove" -> removeNpcs(sender);
            default -> sender.sendMessage("§eUse: /aiplayer create <kingdom name> [1-12], status, remove");
        }
        return true;
    }

    private void createKingdom(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only an in-game player can choose a kingdom location.");
            return;
        }
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /aiplayer create <kingdom name> [1-12]");
            return;
        }
        int count = 12;
        int nameEnd = args.length;
        if (args.length >= 3) {
            try {
                count = Integer.parseInt(args[args.length - 1]);
                nameEnd = args.length - 1;
            } catch (NumberFormatException ignored) {
                // The final argument is part of the kingdom name.
            }
        }
        if (count < 1 || count > 12) {
            sender.sendMessage("§cNPC count must be between 1 and 12.");
            return;
        }
        String kingdom = String.join(" ", Arrays.copyOfRange(args, 1, nameEnd)).trim();
        if (kingdom.isEmpty()) {
            sender.sendMessage("§cPlease provide a kingdom name.");
            return;
        }

        Location center = player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5);
        buildStarterHall(center);
        int created = 0;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2 * i) / count;
            Location at = center.clone().add(Math.cos(angle) * 5, 0, Math.sin(angle) * 5);
            at.setY(at.getWorld().getHighestBlockYAt(at) + 1);
            Villager npc = (Villager) at.getWorld().spawnEntity(at, EntityType.VILLAGER);
            npc.setCustomName("§6" + kingdom + " §7| §fSettler " + (i + 1));
            npc.setCustomNameVisible(true);
            npc.setProfession(Villager.Profession.NONE);
            npc.setVillagerLevel(2);
            npc.setPersistent(true);
            npc.getPersistentDataContainer().set(npcKey, PersistentDataType.BYTE, (byte) 1);
            npc.getPersistentDataContainer().set(kingdomKey, PersistentDataType.STRING, kingdom);
            managedNpcs.add(npc.getUniqueId());
            created++;
        }
        saveNpcIds();
        sender.sendMessage("§aCreated kingdom '" + kingdom + "' with " + created + " villager NPCs and a starter hall.");
        sender.sendMessage("§7Foundation only: NPCs use built-in villager AI. They are not autonomous player bots.");
    }

    private void buildStarterHall(Location center) {
        World world = center.getWorld();
        if (world == null) return;
        int x = center.getBlockX();
        int y = world.getHighestBlockYAt(center);
        int z = center.getBlockZ();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                placeIfReplaceable(world.getBlockAt(x + dx, y, z + dz), Material.OAK_PLANKS);
                if (Math.abs(dx) == 3 || Math.abs(dz) == 3) {
                    for (int dy = 1; dy <= 3; dy++) {
                        placeIfReplaceable(world.getBlockAt(x + dx, y + dy, z + dz), Material.OAK_LOG);
                    }
                    placeIfReplaceable(world.getBlockAt(x + dx, y + 4, z + dz), Material.OAK_PLANKS);
                }
            }
        }
        placeIfReplaceable(world.getBlockAt(x, y + 1, z), Material.CRAFTING_TABLE);
        placeIfReplaceable(world.getBlockAt(x + 1, y + 1, z), Material.BARREL);
    }

    private void placeIfReplaceable(Block block, Material material) {
        if (block.getType().isAir() || block.isLiquid()) block.setType(material, false);
    }

    private void showStatus(CommandSender sender) {
        int loaded = 0;
        for (UUID id : managedNpcs) if (Bukkit.getEntity(id) != null) loaded++;
        sender.sendMessage("§eAIPlayer: §f" + loaded + " / " + managedNpcs.size() + " saved NPCs currently loaded.");
        sender.sendMessage("§7This foundation does not yet include autonomous mining, Nether progression, trading, wars or Hindi chat.");
    }

    private void removeNpcs(CommandSender sender) {
        int removed = 0;
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : new ArrayList<>(world.getEntities())) {
                if (entity.getPersistentDataContainer().has(npcKey, PersistentDataType.BYTE)) {
                    entity.remove();
                    removed++;
                }
            }
        }
        managedNpcs.clear();
        saveNpcIds();
        sender.sendMessage("§aRemoved " + removed + " loaded AIPlayer NPCs and cleared the saved NPC list.");
    }
}
