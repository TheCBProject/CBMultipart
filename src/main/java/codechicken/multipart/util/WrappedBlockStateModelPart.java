package codechicken.multipart.util;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Created by covers1624 on 7/18/26.
 */
public class WrappedBlockStateModelPart implements BlockStateModelPart {

    private final BlockStateModelPart other;

    public WrappedBlockStateModelPart(BlockStateModelPart other) {
        this.other = other;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable Direction direction) {
        return other.getQuads(direction);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return other.useAmbientOcclusion();
    }

    @Override
    public Material.Baked particleMaterial() {
        return other.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return other.materialFlags(); 
    }

    @Override
    public TriState ambientOcclusion() {
        return other.ambientOcclusion();
    }
}
