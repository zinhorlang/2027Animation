package com.royalmc.animation;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class Animation2027 extends JavaPlugin {
    private BukkitTask eventTask;
    private boolean running;
    private int tick;

    @Override
    public void onEnable() {
        getLogger().info("2027Animation habilitado. Comando: /2027");
    }

    @Override
    public void onDisable() {
        stopEvent(false);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("2027animation.admin")) {
            sender.sendMessage("§cVocê não tem permissão para controlar o evento.");
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("stop")) {
            if (!running) sender.sendMessage("§eNão existe animação em execução.");
            else { stopEvent(true); Bukkit.broadcastMessage("§cO evento 2027 foi interrompido."); }
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage("§aConfiguração recarregada.");
            return true;
        }
        if (running) {
            sender.sendMessage("§eA animação já está acontecendo. Use /2027 stop para interromper.");
            return true;
        }
        startEvent(sender);
        return true;
    }

    private void startEvent(CommandSender sender) {
        tick = 0;
        try {
            // Agenda no thread principal do servidor; o estado só muda após agendar com sucesso.
            BukkitTask scheduled = Bukkit.getScheduler().runTaskTimer((Plugin) this, this::runFrame, 0L, 10L);
            eventTask = scheduled;
            running = true;
            Bukkit.broadcastMessage("§5§l✦ ROYALMC APRESENTA: THE NEW ERA ✦");
            Bukkit.broadcastMessage("§dPreparem-se... uma nova era está chegando.");
            sender.sendMessage("§aEvento 2027 iniciado para todos os jogadores online.");
            getLogger().info("Evento 2027 iniciado por " + sender.getName());
        } catch (Throwable error) {
            running = false;
            eventTask = null;
            sender.sendMessage("§cNão foi possível iniciar o evento. Verifique o console.");
            getLogger().severe("Falha ao agendar evento 2027: " + error.getClass().getName() + ": " + error.getMessage());
            error.printStackTrace();
        }
    }

    private void runFrame() {
        if (!running) return;
        try {
            tick++;
            if (tick == 1) {
                titleAll("§5§lTHE NEW ERA", "§7Uma nova história começa agora", 10, 50, 10);
                soundAll(Sound.BLOCK_BEACON_AMBIENT, 0.8f, 0.7f);
            } else if (tick == 4) countdown("3", 0.7f);
            else if (tick == 7) countdown("2", 0.9f);
            else if (tick == 10) countdown("1", 1.1f);
            else if (tick == 13) {
                titleAll("§6§l✦ 2027 ✦", "§d§lFELIZ ANO NOVO!", 5, 100, 20);
                Bukkit.broadcastMessage("§6§l✦ FELIZ 2027! §dQue comece uma nova era no §5§lROYALMC! ✦");
                soundAll(Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            }
            if (tick >= 13 && tick <= 40) {
                portalAndStarParticles();
                if (tick % 3 == 0) launchFireworks();
            }
            if (tick == 41) {
                titleAll("§d§lROYALMC", "§7Obrigado por fazer parte dessa história.", 10, 80, 20);
                Bukkit.broadcastMessage("§5Que 2027 seja lendário! §d❤");
            }
            if (tick >= 52) stopEvent(true);
        } catch (Throwable error) {
            getLogger().severe("Erro durante a animação 2027 no tick " + tick + ": " + error.getMessage());
            error.printStackTrace();
            stopEvent(true);
            Bukkit.broadcastMessage("§cO evento 2027 foi interrompido por um erro. Consulte o console.");
        }
    }

    private void countdown(String number, float pitch) {
        titleAll("§e§l" + number, "§6O futuro está chegando...", 0, 25, 5);
        soundAll(Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, pitch);
    }

    private void portalAndStarParticles() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Location base = player.getLocation().add(0, 1.0, 0);
            World world = player.getWorld();
            world.spawnParticle(Particle.END_ROD, base, 18, 1.2, 1.4, 1.2, 0.025);
            world.spawnParticle(Particle.PORTAL, base, 28, 1.0, 1.2, 1.0, 0.4);
            Particle.DustOptions gold = new Particle.DustOptions(Color.fromRGB(255, 190, 55), 1.5f);
            Particle.DustOptions purple = new Particle.DustOptions(Color.fromRGB(170, 60, 255), 1.5f);
            for (int i = 0; i < 18; i++) {
                double angle = (Math.PI * 2.0 * i / 18.0) + tick * 0.22;
                Location point = base.clone().add(Math.cos(angle) * 1.7, 0.4 + (i % 6) * 0.22, Math.sin(angle) * 1.7);
                world.spawnParticle(i % 2 == 0 ? Particle.DUST : Particle.DUST, point, 1, 0, 0, 0, 0, i % 2 == 0 ? gold : purple);
            }
        }
    }

    private void launchFireworks() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Location origin = player.getLocation().clone().add(
                ThreadLocalRandom.current().nextDouble(-12, 13),
                ThreadLocalRandom.current().nextDouble(8, 15),
                ThreadLocalRandom.current().nextDouble(-12, 13));
            Firework firework = (Firework) player.getWorld().spawnEntity(origin, EntityType.FIREWORK_ROCKET);
            FireworkMeta meta = firework.getFireworkMeta();
            FireworkEffect effect = FireworkEffect.builder()
                .with(FireworkEffect.Type.BALL_LARGE)
                .withColor(Color.fromRGB(255, 190, 55), Color.fromRGB(170, 60, 255), Color.WHITE)
                .withFade(Color.fromRGB(255, 240, 180))
                .trail(true).flicker(true).build();
            meta.addEffect(effect);
            meta.setPower(1);
            firework.setFireworkMeta(meta);
        }
    }

    private void titleAll(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        for (Player player : Bukkit.getOnlinePlayers()) player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
    }

    private void soundAll(Sound sound, float volume, float pitch) {
        for (Player player : Bukkit.getOnlinePlayers()) player.playSound(player.getLocation(), sound, volume, pitch);
    }

    private void stopEvent(boolean cancelTask) {
        running = false;
        if (cancelTask && eventTask != null) eventTask.cancel();
        eventTask = null;
    }
}
