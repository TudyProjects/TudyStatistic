package com.tudysmp.tudystatistic.util;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.util.UUID;

public final class ExternalHooks {

    private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("#,##0.##");

    private Object economyProvider;
    private Method getBalanceMethod;

    public ExternalHooks() {
        setupEconomy();
    }

    public void setupEconomy() {
        try {
            Class<?> economyClass = Class.forName("net.milkbowl.vault.economy.Economy");
            RegisteredServiceProvider<?> rsp = Bukkit.getServicesManager().getRegistration(economyClass);
            if (rsp != null) {
                this.economyProvider = rsp.getProvider();
                this.getBalanceMethod = economyClass.getMethod("getBalance", OfflinePlayer.class);
            }
        } catch (ClassNotFoundException | NoSuchMethodException ignored) {
            this.economyProvider = null;
            this.getBalanceMethod = null;
        }
    }

    public double getBalance(OfflinePlayer player) {
        if (economyProvider == null) {
            setupEconomy();
        }
        if (economyProvider == null || getBalanceMethod == null || player == null) {
            return 0.0;
        }
        try {
            Object res = getBalanceMethod.invoke(economyProvider, player);
            if (res instanceof Number num) {
                return num.doubleValue();
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return 0.0;
    }

    public String formatBalance(double amount) {
        if (amount >= 1_000_000_000_000.0) {
            return NUMBER_FORMAT.format(amount / 1_000_000_000_000.0) + "T";
        }
        if (amount >= 1_000_000_000.0) {
            return NUMBER_FORMAT.format(amount / 1_000_000_000.0) + "B";
        }
        if (amount >= 1_000_000.0) {
            return NUMBER_FORMAT.format(amount / 1_000_000.0) + "M";
        }
        if (amount >= 1_000.0) {
            return NUMBER_FORMAT.format(amount / 1_000.0) + "K";
        }
        return NUMBER_FORMAT.format(amount);
    }

    public int getFriendCount(UUID uuid) {
        Plugin friendsPlugin = Bukkit.getPluginManager().getPlugin("TudyFriends");
        if (friendsPlugin == null || !friendsPlugin.isEnabled()) {
            return 0;
        }
        try {
            Method method = friendsPlugin.getClass().getMethod("getFriendCount", UUID.class);
            Object result = method.invoke(friendsPlugin, uuid);
            if (result instanceof Number num) {
                return num.intValue();
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return 0;
    }

    public long getShards(UUID uuid) {
        Plugin shardPlugin = Bukkit.getPluginManager().getPlugin("TudyShard");
        if (shardPlugin == null || !shardPlugin.isEnabled()) {
            return 0L;
        }
        try {
            Method method = shardPlugin.getClass().getMethod("getShards", UUID.class);
            Object result = method.invoke(shardPlugin, uuid);
            if (result instanceof Number num) {
                return num.longValue();
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return 0L;
    }
}
