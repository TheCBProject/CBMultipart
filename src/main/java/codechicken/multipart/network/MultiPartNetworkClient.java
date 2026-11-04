package codechicken.multipart.network;

import codechicken.multipart.api.part.MultiPart;
import codechicken.multipart.block.TileMultipart;
import codechicken.multipart.init.MultiPartRegistries;
import codechicken.multipart.util.MultipartHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Created by covers1624 on 11/4/26.
 */
public class MultiPartNetworkClient extends MultiPartNetwork {

    public static void initClient() {
        CHANNEL.assignClientHandler(TILE_DESC, MultiPartNetworkClient::handleTileDesc);
        CHANNEL.assignClientHandler(ADD_PART, MultiPartNetworkClient::handleAddPart);
        CHANNEL.assignClientHandler(REM_PART, MultiPartNetworkClient::handleRemPart);
        CHANNEL.assignClientHandler(PART_UPDATE, MultiPartNetworkClient::handlePartUpdate);
        CHANNEL.assignClientHandler(LANDING_EFFECTS, MultiPartNetworkClient::handleLandingEffects);
    }

    private static void handleTileDesc(RegistryFriendlyByteBuf packet, IPayloadContext ctx) {
        var pos = packet.readBlockPos();
        TileMultipart.handleDescPacket(ctx.player().level(), pos, packet);
    }

    private static void handleAddPart(RegistryFriendlyByteBuf packet, IPayloadContext ctx) {
        BlockPos pos = packet.readBlockPos();
        MultipartHelper.addPart(ctx.player().level(), pos, MultiPartRegistries.readPart(packet));
    }

    private static void handleRemPart(RegistryFriendlyByteBuf packet, IPayloadContext ctx) {
        BlockPos pos = packet.readBlockPos();
        byte partIndex = packet.readByte();
        if (ctx.player().level().getBlockEntity(pos) instanceof TileMultipart tile) {
            tile.remPart_impl(tile.getPartList().get(partIndex));
        }
    }

    private static void handlePartUpdate(RegistryFriendlyByteBuf packet, IPayloadContext ctx) {
        BlockPos pos = packet.readBlockPos();
        int partIndex = packet.readByte();
        if (ctx.player().level().getBlockEntity(pos) instanceof TileMultipart tile) {
            MultiPart part = tile.getPartList().get(partIndex);
            if (part != null) {
                part.readUpdate(packet);
            }
        }
    }

    private static void handleLandingEffects(RegistryFriendlyByteBuf packet, IPayloadContext ctx) {
        BlockPos pos = packet.readBlockPos();
        if (ctx.player().level().getBlockEntity(pos) instanceof TileMultipart tile) {
            tile.addLandingEffects(packet.readVector3(), packet.readVarInt());
        }
    }
}
