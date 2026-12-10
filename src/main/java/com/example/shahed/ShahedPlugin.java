package com.example.shahed;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class ShahedPlugin extends JavaPlugin {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("§eИспользуй: /shahed <ник>");
            return true;
        }

        Player target = getServer().getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage("§cИгрок не найден!");
            return true;
        }

        if (!(sender instanceof Player player) && !sender.hasPermission("shahed.use")) {
            return true;
        }

        launchShahed(player != null ? player.getLocation() : target.getLocation(), target);
        getServer().broadcastMessage("§c🚀 Шахед запущен на " + target.getName() + "!");
        return true;
    }

    private void launchShahed(Location start, Player target) {
        // Летим на летучей мыши (она летает сама) — надеваем на неё "корпус"
        Bat bat = start.getWorld().spawn(start, Bat.class, b -> {
            b.setAwareness(Bat.Awareness.BRAINLESS); // летит строго по нашему пути
            b.setCustomName("§e§lШАХЕД-136");
            b.setCustomNameVisible(true);
            b.setInvulnerable(false);
        });

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!bat.isValid() || !target.isOnline()) {
                    cancel();
                    return;
                }

                // Целимся в игрока
                Location to = target.getLocation().add(0, 1, 0);
                Vector dir = to.toVector().subtract(bat.getLocation().toVector());

                if (dir.length() < 2.0) {
                    // 💥 БУМ!
                    bat.remove();
                    bat.getWorld().createExplosion(bat.getLocation(), 4.0f, true, true);
                    bat.getWorld().playSound(bat.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 3f, 1f);
                    cancel();
                    return;
                }

                dir.normalize().multiply(0.7); // скорость шахеда
                bat.setVelocity(dir);
                bat.getWorld().spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, bat.getLocation(), 1, 0, 0, 0, 0.01);

                // Звук мотора раз в секунду
                if (ticks % 20 == 0) {
                    bat.getWorld().playSound(bat.getLocation(), Sound.ENTITY_BEE_LOOP, 2f, 0.5f);
                }

                // 40 секунд полёта — самоликвидация в воздухе
                if (++ticks > 40 * 20) {
                    bat.getWorld().createExplosion(bat.getLocation(), 4.0f, true, true);
                    bat.remove();
                    cancel();
                }
            }
        }.runTaskTimer(this, 0L, 1L);
    }
            }
