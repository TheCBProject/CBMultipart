package codechicken.multipart.network;

import codechicken.lib.packet.StreamNetworkChannel;
import codechicken.lib.packet.StreamNetworkChannel.ClientPacketHandle;
import codechicken.lib.packet.StreamNetworkChannel.ServerPacketHandle;
import codechicken.multipart.api.part.MultiPart;
import codechicken.multipart.block.TileMultipart;
import codechicken.multipart.init.MultiPartRegistries;
import codechicken.multipart.util.ControlKeyModifier;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Consumer;

import static codechicken.multipart.CBMultipart.MOD_ID;

/**
 * Created by covers1624 on 4/30/20.
 */
public class MultiPartNetwork {

    private static final CrashLock LOCK = new CrashLock("Already initialized.");
    protected static final StreamNetworkChannel CHANNEL = new StreamNetworkChannel(MOD_ID);

    public static final ClientPacketHandle TILE_DESC = CHANNEL.playToClient("tile_desc");
    public static final ClientPacketHandle ADD_PART = CHANNEL.playToClient("add_part");
    public static final ClientPacketHandle REM_PART = CHANNEL.playToClient("rem_part");
    public static final ClientPacketHandle PART_UPDATE = CHANNEL.playToClient("part_update");
    public static final ClientPacketHandle LANDING_EFFECTS = CHANNEL.playToClient("landing_effects");

    public static final ServerPacketHandle CONTROL_KEY_MODIFIER = CHANNEL.playToServer("ctrl_key", MultiPartNetwork::handleControlKeyModifier);

    public static void init(IEventBus modBus, ModContainer container) {
        LOCK.lock();
        CHANNEL.init(modBus, container);
    }

    public static void sendDescUpdate(TileMultipart tile) {
        var packet = TILE_DESC.toClient(tile);
        packet.writeBlockPos(tile.getBlockPos());
        tile.writeDesc(packet);
        packet.sendToChunk(tile);
    }

    public static void sendAddPart(TileMultipart tile, MultiPart part) {
        var packet = ADD_PART.toClient(tile);
        packet.writeBlockPos(tile.getBlockPos());
        MultiPartRegistries.writePart(packet, part);
        packet.sendToChunk(tile);
    }

    public static void sendRemPart(TileMultipart tile, int partIdx) {
        var packet = REM_PART.toClient(tile);
        packet.writeBlockPos(tile.getBlockPos());
        packet.writeByte(partIdx);
        packet.sendToChunk(tile);
    }

    public static void sendPartUpdate(MultiPart part, Consumer<RegistryFriendlyByteBuf> func) {
        var packet = PART_UPDATE.toClient(part.tile());
        packet.writeBlockPos(part.pos());
        packet.writeByte(part.tile().getPartList().indexOf(part));
        func.accept(packet);
        packet.sendToChunk(part.tile());
    }

    private static void handleControlKeyModifier(RegistryFriendlyByteBuf packet, IPayloadContext ctx) {
        ControlKeyModifier.setIsControlDown(ctx.player(), packet.readBoolean());
    }
}
