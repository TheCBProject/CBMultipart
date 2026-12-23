package codechicken.multipart.api.part.render;

import codechicken.multipart.api.part.BlockStateModelMultipart;
import codechicken.multipart.util.ProxyBlockAndTintGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.model.data.ModelData;

import java.util.List;

/**
 * A {@link StaticPartRenderer} implementation to render {@link BlockStateModelMultipart}'s {@link BlockStateModelPart}.
 *
 * @see StaticPartRenderer
 * Created by covers1624 on 7/11/21.
 */
public class BlockStatePartBakedModelRenderer<T extends BlockStateModelMultipart> implements StaticPartRenderer<T> {

    @Override
    public void collectParts(ModelData modelData, BlockAndTintGetter level, BlockPos pos, RandomSource rand, List<BlockStateModelPart> parts) {
        var data = modelData.get(BlockStateModelMultipart.BlockStateModelPartData.TYPE);
        if (data == null) return;

        var state = data.state();
        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        // TODO we can likely cache the list used for this collectParts call somewhere if we use an instance class?
        // TODO we need to rewrite tint...
        model.collectParts(new ProxyBlockAndTintGetter(level, pos, state, modelData), pos, state, rand, parts);
    }

    @Override
    public int materialFlags(ModelData modelData, BlockAndTintGetter level, BlockPos pos) {
        var data = modelData.get(BlockStateModelMultipart.BlockStateModelPartData.TYPE);
        if (data == null) return 0;

        var state = data.state();
        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);

        return model.materialFlags(new ProxyBlockAndTintGetter(level, pos, state, modelData), pos, state);
    }
}
