package codechicken.multipart.client;

import codechicken.multipart.init.CBMultipartModContent;
import codechicken.multipart.util.ProxyBlockAndTintGetter;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.model.data.ModelData;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Registry for exposing tint indicies from a multipart block.
 * <p>
 * Created by covers1624 on 7/26/26.
 */
public class MultipartTintRegistry {

    private static final CrashLock LOCK = new CrashLock("Already initialized.");

    private static final Object2IntMap<ProxyTint> tintProxyIndexes = new Object2IntOpenHashMap<>();
    private static final List<BlockTintSource> sources = new CopyOnWriteArrayList<>();

    public static void init(IEventBus modBus) {
        LOCK.lock();

        modBus.addListener(MultipartTintRegistry::onRegisterBlockColorHandlers);
    }

    /**
     * Register (or get) a tint index to proxy through to the given state.
     *
     * @param state     The state to proxy to.
     * @param tintIndex The tint index.
     * @return The tint index to expose via your static renderer.
     */
    public static synchronized int getOrRegisterPassthroughTint(BlockState state, int tintIndex) {
        var key = new ProxyTint(state, tintIndex);
        int ourTintIndex = tintProxyIndexes.getOrDefault(key, -1);
        if (ourTintIndex != -1) return ourTintIndex;

        ourTintIndex = sources.size();
        tintProxyIndexes.put(key, ourTintIndex);
        sources.add(new PassthroughTintSource(ourTintIndex, key));
        return ourTintIndex;
    }

    private static void onRegisterBlockColorHandlers(RegisterColorHandlersEvent.BlockTintSources event) {
        // We register a mutable list here, relying on the fact that vanilla never copies it.
        event.register(sources, CBMultipartModContent.MULTIPART_BLOCK.get());
    }

    private record ProxyTint(BlockState state, int tintIndex) { }

    private record PassthroughTintSource(int tintIndex, ProxyTint proxy) implements BlockTintSource {

        private static BlockColors blockColors() {
            return Minecraft.getInstance().getBlockColors();
        }

        @Override
        public int color(BlockState state) {
            var source = blockColors().getTintSource(proxy.state, proxy.tintIndex);
            if (source == null) return -1;

            return source.color(state);
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            var source = blockColors().getTintSource(proxy.state, proxy.tintIndex);
            if (source == null) return -1;

            return source.colorInWorld(
                    proxy.state,
                    new ProxyBlockAndTintGetter(level, pos, proxy.state, ModelData.EMPTY),
                    pos
            );
        }

        @Override
        public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            var source = blockColors().getTintSource(proxy.state, proxy.tintIndex);
            if (source == null) return -1;

            return source.colorAsTerrainParticle(
                    proxy.state,
                    new ProxyBlockAndTintGetter(level, pos, proxy.state, ModelData.EMPTY),
                    pos
            );
        }
    }
}
