package dev.sfmwirelessextend.gametest;

import ca.teamdman.sfm.common.blockentity.ManagerBlockEntity;
import ca.teamdman.sfm.common.item.DiskItem;
import ca.teamdman.sfm.common.label.LabelPositionHolder;
import ca.teamdman.sfm.common.registry.registration.SFMBlocks;
import ca.teamdman.sfm.common.registry.registration.SFMItems;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.ftb.mods.ftbchunks.api.ClaimResult;
import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.TeamRank;
import dev.ftb.mods.ftbteams.data.PartyTeam;
import dev.ftb.mods.ftbteams.data.TeamManagerImpl;
import dev.sfmwirelessextend.ServerConfig;
import dev.sfmwirelessextend.SfmWirelessExtend;
import dev.sfmwirelessextend.antenna.AntennaTier;
import dev.sfmwirelessextend.antenna.WirelessAntennaBlock;
import dev.sfmwirelessextend.antenna.WirelessAntennaBlockEntity;
import dev.sfmwirelessextend.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Territory rule end to end with the real FTB Chunks / FTB Teams loaded. Dev-only source set
 * (ftbTest): never in the release jar. No cable to the chests; the manager sits next to an advanced
 * antenna (range 48) in the middle of a 48-wide field.
 *
 * <p>The tested chest "t" (x=4) and the helper chest "o" (x=43) are at least two chunks apart, so
 * claiming t's chunk never covers o. Every test has its own batch (batches run one after another)
 * because claims are per chunk and neighbouring test structures could share chunks. Every test uses
 * fresh players and parties and unclaims what it claimed.
 */
@GameTestHolder(SfmWirelessExtend.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TerritoryGameTests {
    private static final String FIELD = "wide_field"; // 48 x 4 x 5, all air
    private static final String PROGRAM = """
            NAME "territory test"
            EVERY 20 TICKS DO
                INPUT FROM a
                OUTPUT TO b
            END
            """;
    private static final BlockPos MANAGER = new BlockPos(23, 1, 2);
    private static final BlockPos ANTENNA = new BlockPos(24, 1, 2);
    private static final BlockPos T = new BlockPos(4, 1, 2);
    private static final BlockPos O = new BlockPos(43, 1, 2);

    private TerritoryGameTests() {
    }

    @GameTest(template = FIELD, timeoutTicks = 200, batch = "territory_own_claim")
    public static void ownTeamClaimIsReachable(GameTestHelper helper) {
        Party a = party(helper, "own");
        claim(helper, a, T);
        setUp(helper, a.player.getUUID(), T, O);
        fill(helper, T, 10);
        helper.succeedWhen(() -> {
            helper.assertTrue(count(helper, O) == 10, "items must move out of own claim");
            cleanup(helper, a);
        });
    }

    @GameTest(template = FIELD, timeoutTicks = 200, batch = "territory_foreign_claim")
    public static void foreignClaimIsDenied(GameTestHelper helper) {
        Party a = party(helper, "fa");
        Party b = party(helper, "fb");
        claim(helper, b, T);
        setUp(helper, a.player.getUUID(), T, O);
        fill(helper, T, 10);
        expectDenied(helper, a, b);
    }

    @GameTest(template = FIELD, timeoutTicks = 200, batch = "territory_foreign_claim_dest")
    public static void foreignClaimIsDeniedAsDestination(GameTestHelper helper) {
        Party a = party(helper, "da");
        Party b = party(helper, "db");
        claim(helper, b, T);
        setUp(helper, a.player.getUUID(), O, T); // t is the output side
        fill(helper, O, 10);
        helper.runAfterDelay(80, () -> {
            boolean ok = count(helper, T) == 0 && count(helper, O) == 10;
            cleanup(helper, a, b);
            helper.assertTrue(ok, "nothing may arrive in the foreign claim");
            helper.succeed();
        });
    }

    @GameTest(template = FIELD, timeoutTicks = 200, batch = "territory_unclaimed")
    public static void unclaimedChunkIsReachable(GameTestHelper helper) {
        Party a = party(helper, "un");
        setUp(helper, a.player.getUUID(), T, O);
        fill(helper, T, 10);
        helper.succeedWhen(() -> {
            helper.assertTrue(count(helper, O) == 10, "items must move in unclaimed chunks");
            cleanup(helper, a);
        });
    }

    @GameTest(template = FIELD, timeoutTicks = 200, batch = "territory_ally_default")
    public static void allyClaimIsDeniedByDefault(GameTestHelper helper) {
        Party a = party(helper, "ya");
        Party b = party(helper, "yb");
        ally(b, a); // b lists a as ally
        claim(helper, b, T);
        setUp(helper, a.player.getUUID(), T, O);
        fill(helper, T, 10);
        helper.assertTrue(!ServerConfig.ALLOW_ALLY_CLAIMS.getAsBoolean(), "default must be false");
        expectDenied(helper, a, b);
    }

    @GameTest(template = FIELD, timeoutTicks = 200, batch = "sfm_wireless_extend_config_ally")
    public static void allyClaimIsReachableWhenConfigured(GameTestHelper helper) {
        boolean original = ServerConfig.ALLOW_ALLY_CLAIMS.getAsBoolean();
        ServerConfig.ALLOW_ALLY_CLAIMS.set(true);
        Party a = party(helper, "za");
        Party b = party(helper, "zb");
        ally(b, a);
        claim(helper, b, T);
        setUp(helper, a.player.getUUID(), T, O);
        fill(helper, T, 10);
        helper.succeedWhen(() -> {
            helper.assertTrue(count(helper, O) == 10, "ally claim must be reachable with allowAllyClaims");
            ServerConfig.ALLOW_ALLY_CLAIMS.set(original);
            cleanup(helper, a, b);
        });
    }

    @GameTest(template = FIELD, timeoutTicks = 200, batch = "territory_no_owner_open")
    public static void ownerlessAntennaReachesUnclaimedChunks(GameTestHelper helper) {
        setUp(helper, null, T, O);
        fill(helper, T, 10);
        helper.succeedWhen(() -> helper.assertTrue(count(helper, O) == 10, "unclaimed is reachable without owner"));
    }

    @GameTest(template = FIELD, timeoutTicks = 200, batch = "territory_no_owner_claimed")
    public static void ownerlessAntennaDoesNotReachClaimedChunks(GameTestHelper helper) {
        Party b = party(helper, "ob");
        claim(helper, b, T);
        setUp(helper, null, T, O);
        fill(helper, T, 10);
        expectDenied(helper, b);
    }

    private static void expectDenied(GameTestHelper helper, Party... parties) {
        helper.runAfterDelay(80, () -> {
            boolean ok = count(helper, T) == 10 && count(helper, O) == 0;
            cleanup(helper, parties);
            helper.assertTrue(ok, "items must stay in the claimed chunk");
            helper.succeed();
        });
    }

    // ---- FTB setup ----

    private record Party(ServerPlayer player, PartyTeam team, List<ChunkDimPos> claimed) {
    }

    private static Party party(GameTestHelper helper, String name) {
        UUID id = UUID.randomUUID();
        String playerName = name + id.toString().substring(0, 6);
        GameProfile profile = new GameProfile(id, playerName);
        ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), profile);
        attachConnection(helper, player, profile);
        TeamManagerImpl manager = (TeamManagerImpl) FTBTeamsAPI.api().getManager();
        manager.playerLoggedIn(player, id, playerName);
        try {
            return new Party(player, manager.createParty(player, "p" + playerName), new ArrayList<>());
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * FTB Teams syncs to the joining player over the network; a plain fake player has no netty
     * channel. Give it a connection on an embedded channel whose listener drops all packets.
     */
    private static void attachConnection(GameTestHelper helper, ServerPlayer player, GameProfile profile) {
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        MinecraftServer server = helper.getLevel().getServer();
        player.connection = new ServerGamePacketListenerImpl(server, connection, player,
                CommonListenerCookie.createInitial(profile, false)) {
            @Override
            public void send(Packet<?> packet) {
                // no client: NeoForge would reject mod payloads without a negotiated channel
            }
        };
    }

    /** {@code owner} lists {@code other} as an ally. */
    private static void ally(Party owner, Party other) {
        try {
            owner.team.addAlly(owner.player.createCommandSourceStack(), List.of(other.player.getGameProfile()));
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
        if (owner.team.getRankForPlayer(other.player.getUUID()) != TeamRank.ALLY) {
            throw new IllegalStateException("ally rank not applied");
        }
    }

    private static void claim(GameTestHelper helper, Party party, BlockPos rel) {
        ChunkDimPos pos = new ChunkDimPos(helper.getLevel(), helper.absolutePos(rel));
        ClaimResult result = FTBChunksAPI.api().getManager().getOrCreateData(party.team)
                .claim(helper.getLevel().getServer().createCommandSourceStack(), pos, false);
        if (!result.isSuccess()) {
            throw new IllegalStateException("claim failed: " + result.getResultId());
        }
        party.claimed.add(pos);
    }

    private static void cleanup(GameTestHelper helper, Party... parties) {
        for (Party party : parties) {
            for (ChunkDimPos pos : party.claimed) {
                FTBChunksAPI.api().getManager().getOrCreateData(party.team)
                        .unclaim(helper.getLevel().getServer().createCommandSourceStack(), pos, false);
            }
            party.claimed.clear();
        }
    }

    // ---- SFM setup ----

    private static void setUp(GameTestHelper helper, UUID owner, BlockPos a, BlockPos b) {
        helper.setBlock(MANAGER, SFMBlocks.MANAGER.get());
        helper.setBlock(ANTENNA, ModBlocks.WIRELESS_ANTENNA.get().defaultBlockState()
                .setValue(WirelessAntennaBlock.TIER, AntennaTier.ADVANCED));
        ((WirelessAntennaBlockEntity) helper.getBlockEntity(ANTENNA)).setOwner(owner);
        helper.setBlock(a, Blocks.CHEST);
        helper.setBlock(b, Blocks.CHEST);

        ItemStack disk = new ItemStack(SFMItems.DISK.get());
        DiskItem.setProgram(disk, PROGRAM);
        LabelPositionHolder.from(disk)
                .add("a", helper.absolutePos(a))
                .add("b", helper.absolutePos(b))
                .save(disk);
        ((ManagerBlockEntity) helper.getBlockEntity(MANAGER)).setItem(0, disk);
    }

    private static void fill(GameTestHelper helper, BlockPos chest, int amount) {
        ((ChestBlockEntity) helper.getBlockEntity(chest)).setItem(0, new ItemStack(Items.COBBLESTONE, amount));
    }

    private static int count(GameTestHelper helper, BlockPos chest) {
        ChestBlockEntity entity = (ChestBlockEntity) helper.getBlockEntity(chest);
        int total = 0;
        for (int slot = 0; slot < entity.getContainerSize(); slot++) {
            total += entity.getItem(slot).getCount();
        }
        return total;
    }
}
