package codechicken.multipart.client;

import codechicken.multipart.api.MultipartClientRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import java.util.List;

import static codechicken.multipart.CBMultipart.MOD_ID;

/**
 * Created by covers1624 on 1/21/25.
 */
public class MultipartTileBakedModel implements DynamicBlockStateModel {

    private final Material.Baked particle;

    public MultipartTileBakedModel(Material.Baked particle) {
        this.particle = particle;
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        var data = level.getModelData(pos);
        var tileData = data.get(MultipartModelData.DATA);
        if (tileData == null) return;

        for (var partAndData : tileData.parts()) {
            var renderer = MultipartClientRegistry.getStaticPartRenderer(partAndData.type());
            if (renderer != null) {
                renderer.collectParts(partAndData.data(), level, pos, random, parts);
            }
        }
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        int flags = 0;

        var data = level.getModelData(pos);
        var tileData = data.get(MultipartModelData.DATA);
        if (tileData == null) return flags;

        for (var partAndData : tileData.parts()) {
            var renderer = MultipartClientRegistry.getStaticPartRenderer(partAndData.type());
            if (renderer != null) {
                flags |= renderer.materialFlags(partAndData.data(), level, pos);
            }
        }

        return flags;
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return 0;
    }

    public static final class Unbaked implements CustomUnbakedBlockStateModel {

        public static final Identifier TYPE = Identifier.fromNamespaceAndPath(MOD_ID, "tile");
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(Unbaked::new);

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            var missingSprite = baker.materials().get(
                    new Material(MissingTextureAtlasSprite.getLocation()),
                    () -> "MultipartTileBakedModel.Unbaked"
            );
            return new MultipartTileBakedModel(missingSprite);
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
        }

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
            return CODEC;
        }
    }
}
