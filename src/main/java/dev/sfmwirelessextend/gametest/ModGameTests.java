package dev.sfmwirelessextend.gametest;

import dev.sfmwirelessextend.SfmWirelessExtend;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Registers the GameTests: the test functions in the vanilla test-function registry, and one
 * function-based test instance per function (all on the {@code empty_field} structure). Only active
 * where NeoForge enables GameTests, i.e. never in production.
 */
public final class ModGameTests {
    /** Tests of one environment run together; a separate environment is a separate batch. */
    public enum Env {
        DEFAULT("default"),
        /** For the test that changes a server config value the other tests read. */
        CONFIG_RANGE("config_range");

        private final String path;

        Env(String path) {
            this.path = path;
        }
    }

    public interface Registrar {
        void add(String name, Consumer<GameTestHelper> function, int maxTicks, Env env);
    }

    private record Spec(String name, Consumer<GameTestHelper> function, int maxTicks, Env env) {
        /** Registry path: snake_case of the test method name. */
        String id() {
            return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT);
        }
    }

    private static final Identifier STRUCTURE = SfmWirelessExtend.id("empty_field"); // 24 x 4 x 5, all air
    private static final List<Spec> SPECS = new ArrayList<>();

    static {
        Registrar registrar = (name, function, maxTicks, env) -> SPECS.add(new Spec(name, function, maxTicks, env));
        WirelessAntennaGameTests.register(registrar);
        BatchLabelGameTests.register(registrar);
    }

    private ModGameTests() {
    }

    public static void init(IEventBus modBus) {
        if (!GameTestHooks.isGametestEnabled()) {
            return;
        }
        modBus.addListener(ModGameTests::registerFunctions);
        modBus.addListener(ModGameTests::registerInstances);
    }

    private static ResourceKey<Consumer<GameTestHelper>> functionKey(String name) {
        return ResourceKey.create(Registries.TEST_FUNCTION, SfmWirelessExtend.id(name));
    }

    private static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            for (Spec spec : SPECS) {
                helper.register(SfmWirelessExtend.id(spec.id()), spec.function());
            }
        });
    }

    private static void registerInstances(RegisterGameTestsEvent event) {
        Map<Env, Holder<TestEnvironmentDefinition<?>>> environments = new EnumMap<>(Env.class);
        for (Env env : Env.values()) {
            environments.put(env, event.registerEnvironment(SfmWirelessExtend.id(env.path),
                    new TestEnvironmentDefinition.AllOf()));
        }
        for (Spec spec : SPECS) {
            var data = new TestData<>(environments.get(spec.env()), STRUCTURE, spec.maxTicks(), 0, true);
            event.registerTest(SfmWirelessExtend.id(spec.id()),
                    new FunctionGameTestInstance(functionKey(spec.id()), data));
        }
    }
}
