package com.example.guiwrapper.economy;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class EconomyService {

    private final String providerName;
    private final EconomyBackend backend;

    private EconomyService(String providerName, EconomyBackend backend) {
        this.providerName = providerName;
        this.backend = backend;
    }

    public boolean isEnabled() {
        return backend != null;
    }

    public String getProviderName() {
        return providerName != null ? providerName : "none";
    }

    public double getBalance(Player player) {
        if (backend == null) return 0.0;
        return backend.getBalance(player);
    }

    public boolean hasBalance(Player player, double amount) {
        return backend != null && backend.getBalance(player) >= amount;
    }

    public boolean withdraw(Player player, double amount) {
        return backend != null && backend.withdraw(player, amount);
    }

    public static EconomyService create(JavaPlugin plugin, String preferredCurrencyId) {
        if (plugin == null) {
            return new EconomyService(null, null);
        }

        Plugin excellentPlugin = plugin.getServer().getPluginManager().getPlugin("ExcellentEconomy");
        if (excellentPlugin == null) {
            excellentPlugin = plugin.getServer().getPluginManager().getPlugin("Excellent Economy");
        }
        if (excellentPlugin != null) {
            EconomyBackend backend = loadExcellentEconomyBackend(excellentPlugin, preferredCurrencyId);
            if (backend != null) {
                return new EconomyService("ExcellentEconomy", backend);
            }
        }

        Plugin vaultPlugin = plugin.getServer().getPluginManager().getPlugin("Vault");
        if (vaultPlugin != null) {
            EconomyBackend backend = loadVaultBackend(plugin);
            if (backend != null) {
                return new EconomyService("Vault", backend);
            }
        }

        return new EconomyService(null, null);
    }

    private static EconomyBackend loadVaultBackend(JavaPlugin plugin) {
        try {
            Class<?> vaultEconomyClass = Class.forName("net.milkbowl.vault.economy.Economy");
            ServicesManager servicesManager = plugin.getServer().getServicesManager();
            RegisteredServiceProvider<?> registration = servicesManager.getRegistration(vaultEconomyClass);
            if (registration == null) {
                return null;
            }

            Object economy = registration.getProvider();
            if (economy == null) {
                return null;
            }

            return new VaultBackend(economy);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static EconomyBackend loadExcellentEconomyBackend(Plugin plugin, String preferredCurrencyId) {
        try {
            Method getAPIMethod = plugin.getClass().getMethod("getAPI");
            Object api = getAPIMethod.invoke(plugin);
            if (api == null) {
                return null;
            }

            String currencyId = preferredCurrencyId;
            if (currencyId == null || currencyId.isBlank()) {
                currencyId = detectDefaultCurrency(api);
            }
            if (currencyId == null || currencyId.isBlank()) {
                return null;
            }
            return new ExcellentEconomyBackend(api, currencyId);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String detectDefaultCurrency(Object api) {
        try {
            Method getCurrencies = api.getClass().getMethod("getCurrencies");
            Object currencies = getCurrencies.invoke(api);
            if (currencies instanceof Set<?> currencySet && !currencySet.isEmpty()) {
                Iterator<?> iterator = currencySet.iterator();
                if (iterator.hasNext()) {
                    Object currency = iterator.next();
                    Method getId = currency.getClass().getMethod("getId");
                    Object id = getId.invoke(currency);
                    if (id instanceof String stringId && !stringId.isBlank()) {
                        return stringId;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static final class ExcellentEconomyBackend implements EconomyBackend {
        private final Object api;
        private final String currencyId;
        private final Method getBalanceMethod;
        private final Method withdrawMethod;

        private ExcellentEconomyBackend(Object api, String currencyId) throws ReflectiveOperationException {
            this.api = api;
            this.currencyId = currencyId;
            this.getBalanceMethod = api.getClass().getMethod("getBalance", org.bukkit.entity.Player.class, String.class);
            this.withdrawMethod = api.getClass().getMethod("withdraw", org.bukkit.entity.Player.class, String.class, double.class);
        }

        @Override
        public double getBalance(Player player) {
            try {
                Object result = getBalanceMethod.invoke(api, player, currencyId);
                if (result instanceof Number number) {
                    return number.doubleValue();
                }
                if (result instanceof String string) {
                    return Double.parseDouble(string);
                }
            } catch (Throwable ignored) {
            }
            return 0.0;
        }

        @Override
        public boolean withdraw(Player player, double amount) {
            try {
                Object result = withdrawMethod.invoke(api, player, currencyId, amount);
                if (result instanceof Boolean bool) {
                    return bool;
                }
            } catch (Throwable ignored) {
            }
            return false;
        }
    }

    private static final class VaultBackend implements EconomyBackend {
        private final Object economy;
        private final Method getBalanceMethod;
        private final Method withdrawMethod;
        private final Method transactionSuccessMethod;

        private VaultBackend(Object economy) throws ReflectiveOperationException {
            this.economy = economy;
            this.getBalanceMethod = economy.getClass().getMethod("getBalance", OfflinePlayer.class);
            this.withdrawMethod = economy.getClass().getMethod("withdrawPlayer", OfflinePlayer.class, double.class);
            this.transactionSuccessMethod = Class.forName("net.milkbowl.vault.economy.EconomyResponse").getMethod("transactionSuccess");
        }

        @Override
        public double getBalance(Player player) {
            try {
                Object result = getBalanceMethod.invoke(economy, player);
                if (result instanceof Number number) {
                    return number.doubleValue();
                }
            } catch (Throwable ignored) {
            }
            return 0.0;
        }

        @Override
        public boolean withdraw(Player player, double amount) {
            try {
                Object response = withdrawMethod.invoke(economy, player, amount);
                if (response == null) return false;
                Object success = transactionSuccessMethod.invoke(response);
                return Boolean.TRUE.equals(success);
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    private interface EconomyBackend {
        double getBalance(Player player);

        boolean withdraw(Player player, double amount);
    }
}
