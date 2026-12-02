package gg.valkyria.reports;

import java.nio.file.*;
import java.io.IOException;

public final class ValkyriaReportsPlugin extends gg.mira.reports.MiraReportsPlugin {
    @Override public void onEnable() {
        Path target = getDataFolder().toPath();
        Path legacy = target.resolveSibling("MiraReports");
        Path marker = target.resolve(".legacy-migration-complete");
        try {
            if (!Files.exists(marker) && Files.isDirectory(legacy)) {
                Path sourceData = legacy.resolve("reports.yml");
                Path destinationData = target.resolve("reports.yml");
                if (Files.exists(sourceData) && Files.exists(destinationData)
                        && Files.mismatch(sourceData, destinationData) != -1L) {
                    throw new IOException("Conflicting report databases; reconcile before startup");
                }
                try (var paths = Files.walk(legacy)) {
                    for (Path source : paths.toList()) {
                        Path destination = target.resolve(legacy.relativize(source));
                        if (Files.isSymbolicLink(source)) throw new IOException("Unexpected symbolic link in legacy data");
                        if (Files.isDirectory(source)) Files.createDirectories(destination);
                        else if (Files.isRegularFile(source) && !Files.exists(destination)) {
                            Files.createDirectories(destination.getParent());
                            Files.copy(source, destination);
                        }
                    }
                }
                Files.createDirectories(target);
                Files.writeString(marker, "Legacy files copied without overwriting.\n", StandardOpenOption.CREATE_NEW);
            }
            Path data = target.resolve("reports.yml");
            if (Files.exists(data)) {
                var yaml = new org.bukkit.configuration.file.YamlConfiguration();
                yaml.load(data.toFile());
                if (yaml.contains("reports") && !yaml.isConfigurationSection("reports")) throw new IOException("Invalid report records");
            }
        } catch (IOException | org.bukkit.configuration.InvalidConfigurationException ex) {
            getLogger().severe("Report migration failed; refusing to load conflicting or invalid data: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        super.onEnable();
    }
}
