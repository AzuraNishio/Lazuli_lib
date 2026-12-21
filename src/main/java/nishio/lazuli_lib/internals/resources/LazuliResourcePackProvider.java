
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
            public PackMetadataResources openMetadata(PackLocationInfo location) {
                return new PathPackResources(location, lazuliGenPath);
            }

            @Override
            public Stream<PackResources> openResources(
                    PackLocationInfo location,
                    Pack.Metadata metadata
            ) {
                return Stream.of(
                        new PathPackResources(location, lazuliGenPath)
                );
            }
        };
    }

    @Override
    public void loadPacks(Consumer<Pack> profileAdder) {
        PackLocationInfo location = new PackLocationInfo(
                "lazuli_generated",
                Component.literal("Lazuli resource packs!"),
                PackSource.BUILT_IN,
                Optional.empty()
        );

        Pack profile = Pack.readMetaAndCreate(
                location,
                createResourcesSupplier(),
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
