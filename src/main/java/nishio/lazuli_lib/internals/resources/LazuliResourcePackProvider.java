
package nishio.lazuli_lib.internals.resources;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import nishio.lazuli_lib.internals.Lazuli_Lib_Client;
import org.jspecify.annotations.NonNull;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class LazuliResourcePackProvider implements RepositorySource {

    private final Path lazuliGenPath;

    public LazuliResourcePackProvider(Path lazuliGenPath) {
        this.lazuliGenPath = lazuliGenPath;
    }

    public static RepositorySource create(Path path) {
        return new LazuliResourcePackProvider(path);
    }

    private Pack.ResourcesSupplier createResourcesSupplier() {
        return new Pack.ResourcesSupplier() {

            @Override
            public @NonNull PackMetadataResources openMetadata(@NonNull PackLocationInfo location) {
                return new PathPackResources(location, lazuliGenPath);
            }

            @Override
            public @NonNull Stream<PackResources> openResources(
                    @NonNull PackLocationInfo location,
                    Pack.@NonNull Metadata metadata
            ) {
                return Stream.of(
                        new PathPackResources(location, lazuliGenPath)
                );
            }
        };
    }

    @Override
    public void loadPacks(@NonNull Consumer<Pack> profileAdder) {
        PackLocationInfo location = new PackLocationInfo(
                "lazuli_gen",
                Component.literal("Lazuli resource packs!"),
                PackSource.BUILT_IN,
                Optional.empty()
        );

        var supplier = createResourcesSupplier();

        Pack profile = Pack.readMetaAndCreate(
                location,
                supplier,
                PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(
                        true,
                        Pack.Position.TOP,
                        true
                )
        );


        if (profile != null) {
            profileAdder.accept(profile);
            Lazuli_Lib_Client.LOGGER.info("Lazuli resources registered!");
        }
    }
}
